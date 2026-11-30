package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.PaymentDao;
import com.cafe.model.transaction.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link PaymentDao}.
 */
public class JdbcPaymentDao implements PaymentDao {
    private static final String BASE_SELECT =
            "SELECT id, sale_id, payment_method, amount_paid, change_amount, payment_status, payment_date "
                    + "FROM payments";

    @Override
    public Optional<Payment> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        return JdbcHelper.queryForObject("Mencari pembayaran berdasarkan ID", sql,
                ps -> ps.setInt(1, id), this::mapRow);
    }

    @Override
    public Optional<Payment> findBySaleId(int saleId) {
        String sql = BASE_SELECT + " WHERE sale_id = ?";
        return JdbcHelper.queryForObject("Mencari pembayaran berdasarkan ID penjualan", sql,
                ps -> ps.setInt(1, saleId), this::mapRow);
    }

    @Override
    public List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (startDate != null) {
            sql.append(" AND payment_date >= ?");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND payment_date < ?");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        sql.append(" ORDER BY payment_date DESC, id DESC");

        return JdbcHelper.queryForList("Mengambil daftar pembayaran berdasarkan rentang tanggal",
                sql.toString(), ps -> {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setObject(i + 1, params.get(i));
                    }
                }, this::mapRow);
    }

    @Override
    public Payment save(Payment payment) {
        String sql = "INSERT INTO payments (sale_id, payment_method, amount_paid, change_amount, "
                + "payment_status, payment_date) VALUES (?, ?, ?, ?, ?, ?) RETURNING id, payment_date";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getSaleId());
            ps.setString(2, payment.getPaymentMethod() != null ? payment.getPaymentMethod() : Payment.METHOD_CASH);
            ps.setBigDecimal(3, payment.getAmountPaid());
            ps.setBigDecimal(4, payment.getChangeAmount());
            ps.setString(5, payment.getPaymentStatus() != null ? payment.getPaymentStatus() : Payment.STATUS_PAID);
            ps.setTimestamp(6, JdbcHelper.toTimestamp(payment.getPaymentDate()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    payment.setId(rs.getInt("id"));
                    payment.setPaymentDate(JdbcHelper.toLocalDateTime(rs.getTimestamp("payment_date")));
                }
            }
            return payment;
        } catch (SQLException e) {
            throw JdbcHelper.translateSqlException("Menyimpan pembayaran", e);
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("id"),
                rs.getInt("sale_id"),
                rs.getString("payment_method"),
                rs.getBigDecimal("amount_paid"),
                rs.getBigDecimal("change_amount"),
                rs.getString("payment_status"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("payment_date"))
        );
    }
}
