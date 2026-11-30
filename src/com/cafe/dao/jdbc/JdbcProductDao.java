package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.ProductDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.master.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link ProductDao}.
 */
public class JdbcProductDao implements ProductDao {
    private static final String BASE_SELECT =
            "SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, "
                    + "p.price, p.stock, p.min_stock, p.is_available, p.created_at, p.updated_at "
                    + "FROM products p "
                    + "JOIN categories c ON p.category_id = c.id";

    @Override
    public Optional<Product> findById(int id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
        return JdbcHelper.queryForObject("Mencari produk berdasarkan ID", sql,
                ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public List<Product> findAll() {
        String sql = BASE_SELECT + " ORDER BY c.id ASC, p.id ASC";
        return JdbcHelper.queryForList("Mengambil seluruh data produk", sql, null, this::mapRow);
    }

    @Override
    public List<Product> findByCategoryId(int categoryId) {
        String sql = BASE_SELECT + " WHERE p.category_id = ? ORDER BY p.name ASC";
        return JdbcHelper.queryForList("Mengambil produk berdasarkan kategori", sql,
                ps -> ps.setInt(1, categoryId), this::mapRow);
    }

    @Override
    public List<Product> findAvailable() {
        String sql = BASE_SELECT + " WHERE p.is_available = TRUE ORDER BY c.id ASC, p.name ASC";
        return JdbcHelper.queryForList("Mengambil produk tersedia", sql, null, this::mapRow);
    }

    @Override
    public List<Product> findLowStock() {
        String sql = BASE_SELECT + " WHERE p.stock <= p.min_stock ORDER BY p.stock ASC, p.name ASC";
        return JdbcHelper.queryForList("Mengambil produk stok menipis", sql, null, this::mapRow);
    }

    @Override
    public List<Product> search(String keyword, Integer categoryId, Boolean onlyAvailable) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String pattern = JdbcHelper.toLikePattern(keyword);
            sql.append(" AND (p.name ILIKE ? ESCAPE '\\' OR p.description ILIKE ? ESCAPE '\\' "
                    + "OR c.name ILIKE ? ESCAPE '\\')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        if (onlyAvailable != null) {
            sql.append(" AND p.is_available = ?");
            params.add(onlyAvailable);
        }

        sql.append(" ORDER BY c.id ASC, p.name ASC");

        return JdbcHelper.queryForList("Mencari dan memfilter produk", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, this::mapRow);
    }

    @Override
    public Product save(Product product) {
        String sql = "INSERT INTO products (category_id, name, description, price, stock, min_stock, is_available) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id, created_at, updated_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getDescription() != null ? product.getDescription() : "");
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getStock());
            ps.setInt(6, product.getMinStock());
            ps.setBoolean(7, product.isAvailable());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    product.setId(rs.getInt("id"));
                    product.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
                    product.setUpdatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
                }
            }
            return product;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan produk", e);
        }
    }

    @Override
    public void update(Product product) {
        String sql = "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, "
                + "stock = ?, min_stock = ?, is_available = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui produk", sql, ps -> {
            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getDescription() != null ? product.getDescription() : "");
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getStock());
            ps.setInt(6, product.getMinStock());
            ps.setBoolean(7, product.isAvailable());
            ps.setInt(8, product.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Produk dengan ID " + product.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Menghapus produk", sql, ps -> ps.setInt(1, id));
        if (affected == 0) {
            throw new DataAccessException("Produk dengan ID " + id + " tidak ditemukan.");
        }
    }

    @Override
    public void updateAvailability(int productId, boolean available) {
        String sql = "UPDATE products SET is_available = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui status ketersediaan produk", sql, ps -> {
            ps.setBoolean(1, available);
            ps.setInt(2, productId);
        });
        if (affected == 0) {
            throw new DataAccessException("Produk dengan ID " + productId + " tidak ditemukan.");
        }
    }

    @Override
    public boolean adjustStock(int productId, int delta) {
        String sql = "UPDATE products SET stock = stock + ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND stock + ? >= 0";
        int affected = JdbcHelper.executeUpdate("Menyesuaikan stok produk", sql, ps -> {
            ps.setInt(1, delta);
            ps.setInt(2, productId);
            ps.setInt(3, delta);
        });
        return affected > 0;
    }

    @Override
    public void updateStock(int productId, int newStock) {
        String sql = "UPDATE products SET stock = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui stok produk", sql, ps -> {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
        });
        if (affected == 0) {
            throw new DataAccessException("Produk dengan ID " + productId + " tidak ditemukan.");
        }
    }

    @Override
    public boolean existsByNameInCategory(String name, int categoryId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM products WHERE LOWER(name) = LOWER(?) AND category_id = ?)";
        return JdbcHelper.queryExists("Memeriksa keberadaan nama produk pada kategori", sql, ps -> {
            ps.setString(1, name);
            ps.setInt(2, categoryId);
        });
    }

    @Override
    public boolean existsByNameInCategoryAndNotId(String name, int categoryId, int excludeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM products "
                + "WHERE LOWER(name) = LOWER(?) AND category_id = ? AND id <> ?)";
        return JdbcHelper.queryExists("Memeriksa duplikasi nama produk pada kategori", sql, ps -> {
            ps.setString(1, name);
            ps.setInt(2, categoryId);
            ps.setInt(3, excludeId);
        });
    }

    @Override
    public boolean isReferencedInTransactions(int productId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM sale_details WHERE product_id = ?) "
                + "OR EXISTS(SELECT 1 FROM purchase_details WHERE product_id = ?) "
                + "OR EXISTS(SELECT 1 FROM stock_movements WHERE product_id = ?)";
        return JdbcHelper.queryExists("Memeriksa referensi transaksi produk", sql, ps -> {
            ps.setInt(1, productId);
            ps.setInt(2, productId);
            ps.setInt(3, productId);
        });
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getBigDecimal("price"),
                rs.getInt("stock"),
                rs.getInt("min_stock"),
                rs.getBoolean("is_available"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at"))
        );
    }
}
