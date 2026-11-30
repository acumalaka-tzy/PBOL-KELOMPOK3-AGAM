package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.SupplierDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.master.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link SupplierDao}.
 */
public class JdbcSupplierDao implements SupplierDao {
    private static final String BASE_SELECT =
            "SELECT id, name, phone, address, created_at FROM suppliers";

    @Override
    public Optional<Supplier> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari supplier berdasarkan ID", sql,
                ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public List<Supplier> findAll() {
        String sql = BASE_SELECT + " ORDER BY id ASC";
        return JdbcHelper.queryForList("Mengambil seluruh data supplier", sql, null, this::mapRow);
    }

    @Override
    public List<Supplier> search(String keyword) {
        String sql = BASE_SELECT
                + " WHERE name ILIKE ? ESCAPE '\\' OR phone ILIKE ? ESCAPE '\\' OR address ILIKE ? ESCAPE '\\'"
                + " ORDER BY id ASC";
        String pattern = JdbcHelper.toLikePattern(keyword);
        return JdbcHelper.queryForList("Mencari data supplier", sql, ps -> {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
        }, this::mapRow);
    }

    @Override
    public Supplier save(Supplier supplier) {
        String sql = "INSERT INTO suppliers (name, phone, address) VALUES (?, ?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, supplier.getName());
            ps.setString(2, supplier.getPhone());
            ps.setString(3, supplier.getAddress());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    supplier.setId(rs.getInt("id"));
                    supplier.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
                }
            }
            return supplier;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan supplier", e);
        }
    }

    @Override
    public void update(Supplier supplier) {
        String sql = "UPDATE suppliers SET name = ?, phone = ?, address = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui supplier", sql, ps -> {
            ps.setString(1, supplier.getName());
            ps.setString(2, supplier.getPhone());
            ps.setString(3, supplier.getAddress());
            ps.setInt(4, supplier.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Supplier dengan ID " + supplier.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Menghapus supplier", sql, ps -> ps.setInt(1, id));
        if (affected == 0) {
            throw new DataAccessException("Supplier dengan ID " + id + " tidak ditemukan.");
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT EXISTS(SELECT 1 FROM suppliers WHERE LOWER(name) = LOWER(?))";
        return JdbcHelper.queryExists("Memeriksa keberadaan nama supplier", sql,
                ps -> ps.setString(1, name));
    }

    @Override
    public boolean existsByNameAndNotId(String name, int excludeId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM suppliers WHERE LOWER(name) = LOWER(?) AND id <> ?)";
        return JdbcHelper.queryExists("Memeriksa duplikasi nama supplier", sql, ps -> {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
        });
    }

    @Override
    public boolean hasPurchases(int supplierId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM purchases WHERE supplier_id = ?)";
        return JdbcHelper.queryExists("Memeriksa riwayat pembelian supplier", sql,
                ps -> ps.setInt(1, supplierId));
    }

    private Supplier mapRow(ResultSet rs) throws SQLException {
        return new Supplier(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("address"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at"))
        );
    }
}
