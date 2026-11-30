package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.CafeSettingDao;
import com.cafe.model.master.CafeSetting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link CafeSettingDao}.
 */
public class JdbcCafeSettingDao implements CafeSettingDao {
    @Override
    public Optional<CafeSetting> getSettings() {
        String sql = "SELECT id, cafe_name, address, phone, receipt_footer "
                + "FROM cafe_settings ORDER BY id ASC LIMIT 1";
        return JdbcHelper.queryForObject("Mengambil pengaturan kafe", sql, null, this::mapRow);
    }

    @Override
    public CafeSetting saveOrUpdate(CafeSetting setting) {
        Optional<CafeSetting> existing = getSettings();
        if (existing.isPresent()) {
            int id = existing.get().getId();
            String sql = "UPDATE cafe_settings SET cafe_name = ?, address = ?, phone = ?, receipt_footer = ? "
                    + "WHERE id = ?";
            JdbcHelper.executeUpdate("Memperbarui pengaturan kafe", sql, ps -> {
                ps.setString(1, setting.getCafeName());
                ps.setString(2, setting.getAddress());
                ps.setString(3, setting.getPhone());
                ps.setString(4, setting.getReceiptFooter() != null ? setting.getReceiptFooter() : "");
                ps.setInt(5, id);
            });
            setting.setId(id);
            return setting;
        }

        String sql = "INSERT INTO cafe_settings (cafe_name, address, phone, receipt_footer) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, setting.getCafeName());
            ps.setString(2, setting.getAddress());
            ps.setString(3, setting.getPhone());
            ps.setString(4, setting.getReceiptFooter() != null ? setting.getReceiptFooter() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    setting.setId(rs.getInt("id"));
                }
            }
            return setting;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan pengaturan kafe", e);
        }
    }

    private CafeSetting mapRow(ResultSet rs) throws SQLException {
        return new CafeSetting(
                rs.getInt("id"),
                rs.getString("cafe_name"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getString("receipt_footer")
        );
    }
}
