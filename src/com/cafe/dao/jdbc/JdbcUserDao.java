package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.UserDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.user.Admin;
import com.cafe.model.user.Cashier;
import com.cafe.model.user.Role;
import com.cafe.model.user.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link UserDao}.
 */
public class JdbcUserDao implements UserDao {
    private static final String BASE_SELECT =
            "SELECT id, full_name, username, password_hash, role, is_active, created_at FROM users";

    @Override
    public Optional<User> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari pengguna berdasarkan ID", sql,
                ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = BASE_SELECT + " WHERE LOWER(username) = LOWER(?)";
        return JdbcHelper.queryForObject("Mencari pengguna berdasarkan username", sql,
                ps -> ps.setString(1, username), this::mapRow);
    }

    @Override
    public List<User> findAll() {
        String sql = BASE_SELECT + " ORDER BY id ASC";
        return JdbcHelper.queryForList("Mengambil seluruh data pengguna", sql, null, this::mapRow);
    }

    @Override
    public List<User> search(String keyword) {
        String sql = BASE_SELECT
                + " WHERE full_name ILIKE ? ESCAPE '\\' OR username ILIKE ? ESCAPE '\\' OR role ILIKE ? ESCAPE '\\'"
                + " ORDER BY id ASC";
        String pattern = JdbcHelper.toLikePattern(keyword);
        return JdbcHelper.queryForList("Mencari data pengguna", sql, ps -> {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
        }, this::mapRow);
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (full_name, username, password_hash, role, is_active) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setBoolean(5, user.isActive());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt("id"));
                    user.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
                }
            }
            return user;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan pengguna", e);
        }
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET full_name = ?, username = ?, role = ?, is_active = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui pengguna", sql, ps -> {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getRole().name());
            ps.setBoolean(4, user.isActive());
            ps.setInt(5, user.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Pengguna dengan ID " + user.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void updatePassword(int userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui password pengguna", sql, ps -> {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
        });
        if (affected == 0) {
            throw new DataAccessException("Pengguna dengan ID " + userId + " tidak ditemukan.");
        }
    }

    @Override
    public void updateActiveStatus(int userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui status aktif pengguna", sql, ps -> {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
        });
        if (affected == 0) {
            throw new DataAccessException("Pengguna dengan ID " + userId + " tidak ditemukan.");
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT EXISTS(SELECT 1 FROM users WHERE LOWER(username) = LOWER(?))";
        return JdbcHelper.queryExists("Memeriksa keberadaan username", sql,
                ps -> ps.setString(1, username));
    }

    @Override
    public boolean existsByUsernameAndNotId(String username, int excludeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) AND id <> ?)";
        return JdbcHelper.queryExists("Memeriksa duplikasi username", sql, ps -> {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
        });
    }

    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String fullName = rs.getString("full_name");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        Role role = Role.fromString(rs.getString("role"));
        boolean active = rs.getBoolean("is_active");
        LocalDateTime createdAt = JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at"));

        if (role == Role.ADMIN) {
            return new Admin(id, fullName, username, passwordHash, active, createdAt);
        }
        return new Cashier(id, fullName, username, passwordHash, active, createdAt);
    }
}
