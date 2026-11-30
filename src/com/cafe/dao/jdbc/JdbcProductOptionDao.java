package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.ProductOptionDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link ProductOptionDao}.
 */
public class JdbcProductOptionDao implements ProductOptionDao {
    private static final String GROUP_SELECT =
            "SELECT id, product_id, group_name, selection_type, is_required, min_select, max_select "
                    + "FROM product_option_groups";

    private static final String VALUE_SELECT =
            "SELECT id, group_id, option_name, additional_price, is_active FROM product_option_values";

    @Override
    public List<ProductOptionGroup> findGroupsByProductId(int productId) {
        String sql = GROUP_SELECT + " WHERE product_id = ? ORDER BY id ASC";
        return JdbcHelper.queryForList("Mengambil kelompok opsi produk", sql,
                ps -> ps.setInt(1, productId), this::mapGroupRow);
    }

    @Override
    public Optional<ProductOptionGroup> findGroupById(int groupId) {
        String sql = GROUP_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari kelompok opsi produk", sql,
                ps -> ps.setInt(1, groupId), this::mapGroupRow);
    }

    @Override
    public ProductOptionGroup saveGroup(ProductOptionGroup group) {
        String sql = "INSERT INTO product_option_groups "
                + "(product_id, group_name, selection_type, is_required, min_select, max_select) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, group.getProductId());
            ps.setString(2, group.getGroupName());
            ps.setString(3, group.getSelectionType());
            ps.setBoolean(4, group.isRequired());
            ps.setInt(5, group.getMinSelect());
            ps.setInt(6, group.getMaxSelect());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    group.setId(rs.getInt("id"));
                }
            }
            return group;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan kelompok opsi produk", e);
        }
    }

    @Override
    public void updateGroup(ProductOptionGroup group) {
        String sql = "UPDATE product_option_groups "
                + "SET product_id = ?, group_name = ?, selection_type = ?, is_required = ?, "
                + "min_select = ?, max_select = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui kelompok opsi produk", sql, ps -> {
            ps.setInt(1, group.getProductId());
            ps.setString(2, group.getGroupName());
            ps.setString(3, group.getSelectionType());
            ps.setBoolean(4, group.isRequired());
            ps.setInt(5, group.getMinSelect());
            ps.setInt(6, group.getMaxSelect());
            ps.setInt(7, group.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Kelompok opsi dengan ID " + group.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void deleteGroupById(int groupId) {
        String sql = "DELETE FROM product_option_groups WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Menghapus kelompok opsi produk", sql,
                ps -> ps.setInt(1, groupId));
        if (affected == 0) {
            throw new DataAccessException("Kelompok opsi dengan ID " + groupId + " tidak ditemukan.");
        }
    }

    @Override
    public List<ProductOptionValue> findValuesByGroupId(int groupId) {
        String sql = VALUE_SELECT + " WHERE group_id = ? ORDER BY id ASC";
        return JdbcHelper.queryForList("Mengambil nilai opsi produk", sql,
                ps -> ps.setInt(1, groupId), this::mapValueRow);
    }

    @Override
    public Optional<ProductOptionValue> findValueById(int valueId) {
        String sql = VALUE_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari nilai opsi produk", sql,
                ps -> ps.setInt(1, valueId), this::mapValueRow);
    }

    @Override
    public ProductOptionValue saveValue(ProductOptionValue value) {
        String sql = "INSERT INTO product_option_values (group_id, option_name, additional_price, is_active) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, value.getGroupId());
            ps.setString(2, value.getOptionName());
            ps.setBigDecimal(3, value.getAdditionalPrice());
            ps.setBoolean(4, value.isActive());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    value.setId(rs.getInt("id"));
                }
            }
            return value;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan nilai opsi produk", e);
        }
    }

    @Override
    public void updateValue(ProductOptionValue value) {
        String sql = "UPDATE product_option_values "
                + "SET group_id = ?, option_name = ?, additional_price = ?, is_active = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui nilai opsi produk", sql, ps -> {
            ps.setInt(1, value.getGroupId());
            ps.setString(2, value.getOptionName());
            ps.setBigDecimal(3, value.getAdditionalPrice());
            ps.setBoolean(4, value.isActive());
            ps.setInt(5, value.getId());
        });
        if (affected == 0) {
            throw new DataAccessException("Nilai opsi dengan ID " + value.getId() + " tidak ditemukan.");
        }
    }

    @Override
    public void deleteValueById(int valueId) {
        String sql = "DELETE FROM product_option_values WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Menghapus nilai opsi produk", sql,
                ps -> ps.setInt(1, valueId));
        if (affected == 0) {
            throw new DataAccessException("Nilai opsi dengan ID " + valueId + " tidak ditemukan.");
        }
    }

    private ProductOptionGroup mapGroupRow(ResultSet rs) throws SQLException {
        return new ProductOptionGroup(
                rs.getInt("id"),
                rs.getInt("product_id"),
                rs.getString("group_name"),
                rs.getString("selection_type"),
                rs.getBoolean("is_required"),
                rs.getInt("min_select"),
                rs.getInt("max_select")
        );
    }

    private ProductOptionValue mapValueRow(ResultSet rs) throws SQLException {
        return new ProductOptionValue(
                rs.getInt("id"),
                rs.getInt("group_id"),
                rs.getString("option_name"),
                rs.getBigDecimal("additional_price"),
                rs.getBoolean("is_active")
        );
    }
}
