package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Utilitas internal bersama untuk implementasi DAO JDBC agar bebas duplikasi boilerplate.
 */
public final class JdbcHelper {
    @FunctionalInterface
    public interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private JdbcHelper() {
    }

    public static <T> Optional<T> queryForObject(String operation, String sql,
                                                 StatementBinder binder, RowMapper<T> mapper) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(mapper.map(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw translateSqlException(operation, e);
        }
    }

    public static <T> List<T> queryForList(String operation, String sql,
                                           StatementBinder binder, RowMapper<T> mapper) {
        List<T> results = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw translateSqlException(operation, e);
        }
    }

    public static int executeUpdate(String operation, String sql, StatementBinder binder) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translateSqlException(operation, e);
        }
    }

    public static boolean queryExists(String operation, String sql, StatementBinder binder) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw translateSqlException(operation, e);
        }
    }

    public static String toLikePattern(String keyword) {
        String clean = keyword == null ? "" : keyword.trim();
        String escaped = clean
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    public static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    public static Timestamp toTimestamp(LocalDateTime dateTime) {
        return Timestamp.valueOf(dateTime != null ? dateTime : LocalDateTime.now());
    }

    public static DataAccessException translateSqlException(String operation, SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return new DataAccessException(operation + " gagal: data unik sudah terdaftar.", state, e);
        }
        if ("23503".equals(state)) {
            return new DataAccessException(
                    operation + " gagal: data masih direferensikan atau referensi tidak valid.", state, e);
        }
        if ("23514".equals(state)) {
            return new DataAccessException(
                    operation + " gagal: nilai tidak memenuhi batasan data database.", state, e);
        }
        return new DataAccessException(operation + " gagal: " + e.getMessage(), state, e);
    }
}
