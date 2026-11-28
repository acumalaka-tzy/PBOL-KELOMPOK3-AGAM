package com.cafe.config;

import com.cafe.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Pengelola koneksi JDBC PostgreSQL dan transaksi database (commit/rollback).
 */
public final class DatabaseConnection {
    private static final String DRIVER_CLASS = "org.postgresql.Driver";
    private static final String DEFAULT_PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/warkop_agam_pos";

    private static final ThreadLocal<Connection> TRANSACTION_CONNECTION = new ThreadLocal<>();

    private static volatile String configuredUrl;
    private static volatile String configuredUsername;
    private static volatile String configuredPassword;
    private static volatile boolean driverLoaded;

    @FunctionalInterface
    public interface TransactionAction<T> {
        T execute(Connection connection) throws Exception;
    }

    @FunctionalInterface
    public interface VoidTransactionAction {
        void execute(Connection connection) throws Exception;
    }

    private DatabaseConnection() {
    }

    /**
     * Mengatur parameter koneksi secara terprogram (berguna untuk pengujian atau konfigurasi dinamis).
     */
    public static void configure(String url, String username, String password) {
        configuredUrl = Objects.requireNonNull(url, "URL database tidak boleh null").trim();
        configuredUsername = username != null ? username.trim() : "";
        configuredPassword = password != null ? password : "";
    }

    /**
     * Menghapus override konfigurasi terprogram sehingga kembali membaca db.properties / environment.
     */
    public static void resetConfiguration() {
        configuredUrl = null;
        configuredUsername = null;
        configuredPassword = null;
    }

    /**
     * Membuka koneksi baru atau mengembalikan koneksi transaksi aktif pada thread saat ini.
     * Jika sedang berada di dalam {@link #executeInTransaction}, pemanggilan {@code close()}
     * pada koneksi yang dikembalikan tidak menutup koneksi fisik hingga transaksi selesai.
     */
    public static Connection getConnection() throws SQLException {
        Connection txConn = TRANSACTION_CONNECTION.get();
        if (txConn != null && !txConn.isClosed()) {
            return wrapNonClosingConnection(txConn);
        }

        ensureDriverLoaded();
        Properties config = loadConfiguration();
        String url = config.getProperty("db.url", DEFAULT_URL).trim();
        String username = config.getProperty("db.username", "postgres").trim();
        String password = config.getProperty("db.password", "");
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Memeriksa apakah koneksi ke database PostgreSQL berhasil dilakukan.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Memastikan koneksi berhasil atau melempar DataAccessException dengan pesan jelas.
     */
    public static void verifyConnectionOrThrow() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next() || rs.getInt(1) != 1) {
                throw new DataAccessException("Koneksi database gagal diverifikasi.");
            }
        } catch (SQLException e) {
            throw new DataAccessException(
                    "Gagal terhubung ke database PostgreSQL. Periksa konfigurasi db.properties: " + e.getMessage(),
                    e.getSQLState(), e);
        }
    }

    /**
     * Menjalankan blok operasi di dalam satu transaksi JDBC (autoCommit = false).
     * Otomatis commit jika berhasil dan rollback jika terjadi exception.
     */
    public static <T> T executeInTransaction(TransactionAction<T> action) {
        Objects.requireNonNull(action, "Aksi transaksi tidak boleh null");

        Connection existingTx = TRANSACTION_CONNECTION.get();
        if (existingTx != null) {
            try {
                return action.execute(wrapNonClosingConnection(existingTx));
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new DataAccessException("Kesalahan pada transaksi database: " + e.getMessage(), e);
            }
        }

        Connection physicalConn = null;
        boolean originalAutoCommit = true;
        try {
            physicalConn = getConnection();
            originalAutoCommit = physicalConn.getAutoCommit();
            physicalConn.setAutoCommit(false);
            TRANSACTION_CONNECTION.set(physicalConn);

            T result = action.execute(wrapNonClosingConnection(physicalConn));
            physicalConn.commit();
            return result;
        } catch (RuntimeException e) {
            rollbackQuietly(physicalConn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(physicalConn);
            throw new DataAccessException("Transaksi database gagal: " + e.getMessage(), e.getSQLState(), e);
        } catch (Exception e) {
            rollbackQuietly(physicalConn);
            throw new DataAccessException("Transaksi dibatalkan karena kesalahan: " + e.getMessage(), e);
        } finally {
            TRANSACTION_CONNECTION.remove();
            if (physicalConn != null) {
                try {
                    physicalConn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                    // Abaikan kegagalan pemulihan autoCommit saat penutupan koneksi
                }
                closeQuietly(physicalConn);
            }
        }
    }

    /**
     * Menjalankan blok operasi tanpa nilai kembalian di dalam satu transaksi JDBC.
     */
    public static void runInTransaction(VoidTransactionAction action) {
        Objects.requireNonNull(action, "Aksi transaksi tidak boleh null");
        executeInTransaction((TransactionAction<Void>) conn -> {
            action.execute(conn);
            return null;
        });
    }

    /**
     * Helper transaksi untuk pemanggilan lambda tanpa parameter koneksi eksplisit.
     */
    public static <T> T inTransaction(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "Supplier transaksi tidak boleh null");
        return executeInTransaction((TransactionAction<T>) conn -> supplier.get());
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed() && !conn.getAutoCommit()) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
                // Abaikan error rollback sekunder
            }
        }
    }

    public static void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
                // Abaikan error penutupan resource
            }
        }
    }

    private static synchronized void ensureDriverLoaded() throws SQLException {
        if (driverLoaded) {
            return;
        }
        try {
            Class.forName(DRIVER_CLASS);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver PostgreSQL JDBC tidak ditemukan (" + DRIVER_CLASS + "). "
                    + "Pastikan lib/postgresql-jdbc.jar ada pada classpath.", e);
        }
    }

    private static Properties loadConfiguration() {
        Properties props = new Properties();

        Path filePath = Paths.get(DEFAULT_PROPERTIES_FILE);
        if (Files.isRegularFile(filePath)) {
            try (InputStream in = Files.newInputStream(filePath)) {
                props.load(in);
            } catch (IOException e) {
                throw new DataAccessException("Gagal membaca file konfigurasi " + DEFAULT_PROPERTIES_FILE, e);
            }
        } else {
            try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(DEFAULT_PROPERTIES_FILE)) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException e) {
                throw new DataAccessException("Gagal membaca konfigurasi " + DEFAULT_PROPERTIES_FILE + " dari classpath", e);
            }
        }

        overrideFromEnv(props, "db.url", "DB_URL");
        overrideFromEnv(props, "db.username", "DB_USERNAME");
        overrideFromEnv(props, "db.password", "DB_PASSWORD");

        if (configuredUrl != null) {
            props.setProperty("db.url", configuredUrl);
        }
        if (configuredUsername != null) {
            props.setProperty("db.username", configuredUsername);
        }
        if (configuredPassword != null) {
            props.setProperty("db.password", configuredPassword);
        }
        return props;
    }

    private static void overrideFromEnv(Properties props, String propKey, String envKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            props.setProperty(propKey, envVal.trim());
        }
    }

    private static Connection wrapNonClosingConnection(Connection target) {
        return (Connection) Proxy.newProxyInstance(
                DatabaseConnection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName()) && method.getParameterCount() == 0) {
                        return null;
                    }
                    try {
                        return method.invoke(target, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getTargetException();
                    }
                }
        );
    }
}
