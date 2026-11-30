package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.StockMovementDao;
import com.cafe.model.transaction.StockMovement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC PostgreSQL untuk {@link StockMovementDao}.
 */
public class JdbcStockMovementDao implements StockMovementDao {
    private static final String BASE_SELECT =
            "SELECT sm.id, sm.product_id, p.name AS product_name, sm.user_id, u.full_name AS user_name, "
                    + "sm.movement_type, sm.quantity, sm.reference_type, sm.reference_id, "
                    + "sm.notes, sm.created_at "
                    + "FROM stock_movements sm "
                    + "JOIN products p ON sm.product_id = p.id "
                    + "JOIN users u ON sm.user_id = u.id";

    @Override
    public List<StockMovement> findAll() {
        String sql = BASE_SELECT + " ORDER BY sm.created_at DESC, sm.id DESC";
        return JdbcHelper.queryForList("Mengambil riwayat pergerakan stok", sql, null, this::mapRow);
    }

    @Override
    public List<StockMovement> findByProductId(int productId) {
        String sql = BASE_SELECT + " WHERE sm.product_id = ? ORDER BY sm.created_at DESC, sm.id DESC";
        return JdbcHelper.queryForList("Mengambil riwayat stok produk", sql,
                ps -> ps.setInt(1, productId), this::mapRow);
    }

    @Override
    public List<StockMovement> search(LocalDate startDate, LocalDate endDate,
                                      Integer productId, String movementType) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (startDate != null) {
            sql.append(" AND sm.created_at >= ?");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND sm.created_at < ?");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        if (productId != null && productId > 0) {
            sql.append(" AND sm.product_id = ?");
            params.add(productId);
        }
        if (movementType != null && !movementType.isBlank()) {
            sql.append(" AND sm.movement_type = ?");
            params.add(movementType.trim().toUpperCase());
        }

        sql.append(" ORDER BY sm.created_at DESC, sm.id DESC");

        return JdbcHelper.queryForList("Mencari riwayat pergerakan stok", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, this::mapRow);
    }

    @Override
    public StockMovement save(StockMovement movement) {
        String sql = "INSERT INTO stock_movements (product_id, user_id, movement_type, quantity, "
                + "reference_type, reference_id, notes, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movement.getProductId());
            ps.setInt(2, movement.getUserId());
            ps.setString(3, movement.getMovementType());
            ps.setInt(4, movement.getQuantity());
            ps.setString(5, movement.getReferenceType());
            if (movement.getReferenceId() != null) {
                ps.setInt(6, movement.getReferenceId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setString(7, movement.getNotes() != null ? movement.getNotes() : "");
            ps.setTimestamp(8, JdbcHelper.toTimestamp(movement.getCreatedAt()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    movement.setId(rs.getInt("id"));
                    movement.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
                }
            }
            return movement;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan riwayat pergerakan stok", e);
        }
    }

    private StockMovement mapRow(ResultSet rs) throws SQLException {
        int rawRefId = rs.getInt("reference_id");
        Integer refId = rs.wasNull() ? null : rawRefId;
        return new StockMovement(
                rs.getInt("id"),
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getInt("user_id"),
                rs.getString("user_name"),
                rs.getString("movement_type"),
                rs.getInt("quantity"),
                rs.getString("reference_type"),
                refId,
                rs.getString("notes"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at"))
        );
    }
}
