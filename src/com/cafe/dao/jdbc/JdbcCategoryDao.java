package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.CategoryDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.master.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link CategoryDao}.
 */
public class JdbcCategoryDao implements CategoryDao {
    private static final String BASE_SELECT =
            "SELECT id, name, description, created_at FROM categories";

    @Override
    public Optional<Category> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari kategori berdasarkan ID", sql,
                ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public Optional<Category> findByName(String name) {
        String sql = BASE_SELECT + " WHERE LOWER(name) = LOWER(?)";
        return JdbcHelper.queryForObject("Mencari kategori berdasarkan nama", sql,
                ps -> ps.setString(1, name), this::mapRow);
    }

    @Override
    public List<Category> findAll() {
        String sql = BASE_SELECT + " ORDER BY id ASC";
        return JdbcHelper.queryForList("Mengambil seluruh kategori", sql, null, this::mapRow);
    }

    @Override
    public List<Category> search(String keyword) {
        String sql = BASE_SELECT
                + " WHERE name ILIKE ? ESCAPE '\\' OR description ILIKE ? ESCAPE '\\'"
                + " ORDER BY id ASC";
        String pattern = JdbcHelper.toLikePattern(keyword);
        return JdbcHelper.queryForList("Mencari kategori", sql, ps -> {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
        }, this::mapRow);
    }

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription() != null ? category.getDescription() : "");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    category.setId(rs.getInt("id"));
                    category.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
                }
            }
            return category;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan kategori", e);
        }
    }

    @Override
    public void update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui kategori", sql, ps -> {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription() != null ? category.getDescription() : "");
            ps.setInt(3, category.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Kategori dengan ID " + category.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Menghapus kategori", sql, ps -> ps.setInt(1, id));
        if (affected == 0) {
            throw new DataAccessException("Kategori dengan ID " + id + " tidak ditemukan.");
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT EXISTS(SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?))";
        return JdbcHelper.queryExists("Memeriksa keberadaan nama kategori", sql,
                ps -> ps.setString(1, name));
    }

    @Override
    public boolean existsByNameAndNotId(String name, int excludeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ?)";
        return JdbcHelper.queryExists("Memeriksa duplikasi nama kategori", sql, ps -> {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
        });
    }

    @Override
    public boolean isUsedByProducts(int categoryId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM products WHERE category_id = ?)";
        return JdbcHelper.queryExists("Memeriksa penggunaan kategori pada produk", sql,
                ps -> ps.setInt(1, categoryId));
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at"))
        );
    }
}
