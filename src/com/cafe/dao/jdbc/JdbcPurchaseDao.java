package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.PurchaseDao;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link PurchaseDao}.
 */
public class JdbcPurchaseDao implements PurchaseDao {
    private static final DateTimeFormatter NUMBER_DATE_FMT = DateTimeFormatter.BASIC_ISO_DATE;

    private static final String BASE_SELECT =
            "SELECT p.id, p.supplier_id, s.name AS supplier_name, p.user_id, u.full_name AS admin_name, "
                    + "p.purchase_number, p.total_amount, p.purchase_date "
                    + "FROM purchases p "
                    + "JOIN suppliers s ON p.supplier_id = s.id "
                    + "JOIN users u ON p.user_id = u.id";

    @Override
    public Optional<Purchase> findById(int id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
        Optional<Purchase> purchaseOpt = JdbcHelper.queryForObject("Mencari pembelian stok", sql,
                ps -> ps.setInt(1, id), this::mapHeaderRow);
        purchaseOpt.ifPresent(p -> p.setDetails(findDetailsByPurchaseId(p.getId())));
        return purchaseOpt;
    }

    @Override
    public Optional<Purchase> findByPurchaseNumber(String purchaseNumber) {
        String sql = BASE_SELECT + " WHERE p.purchase_number = ?";
        Optional<Purchase> purchaseOpt = JdbcHelper.queryForObject("Mencari pembelian berdasarkan nomor", sql,
                ps -> ps.setString(1, purchaseNumber), this::mapHeaderRow);
        purchaseOpt.ifPresent(p -> p.setDetails(findDetailsByPurchaseId(p.getId())));
        return purchaseOpt;
    }

    @Override
    public List<Purchase> findAll() {
        String sql = BASE_SELECT + " ORDER BY p.purchase_date DESC, p.id DESC";
        return JdbcHelper.queryForList("Mengambil seluruh riwayat pembelian", sql, null, this::mapHeaderRow);
    }

    @Override
    public List<Purchase> search(LocalDate startDate, LocalDate endDate, Integer supplierId, String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (startDate != null) {
            sql.append(" AND p.purchase_date >= ?");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND p.purchase_date < ?");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        if (supplierId != null && supplierId > 0) {
            sql.append(" AND p.supplier_id = ?");
            params.add(supplierId);
        }
        if (keyword != null && !keyword.isBlank()) {
            String pattern = JdbcHelper.toLikePattern(keyword);
            sql.append(" AND (p.purchase_number ILIKE ? ESCAPE '\\' OR s.name ILIKE ? ESCAPE '\\' "
                    + "OR u.full_name ILIKE ? ESCAPE '\\')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY p.purchase_date DESC, p.id DESC");

        return JdbcHelper.queryForList("Mencari dan memfilter pembelian", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, this::mapHeaderRow);
    }

    @Override
    public List<PurchaseDetail> findDetailsByPurchaseId(int purchaseId) {
        String sql = "SELECT pd.id, pd.purchase_id, pd.product_id, pr.name AS product_name, "
                + "pd.quantity, pd.purchase_price, pd.subtotal "
                + "FROM purchase_details pd "
                + "JOIN products pr ON pd.product_id = pr.id "
                + "WHERE pd.purchase_id = ? ORDER BY pd.id ASC";
        return JdbcHelper.queryForList("Mengambil detail pembelian stok", sql,
                ps -> ps.setInt(1, purchaseId), this::mapDetailRow);
    }

    @Override
    public Purchase save(Purchase purchase) {
        return DatabaseConnection.executeInTransaction(conn -> {
            String headerSql = "INSERT INTO purchases (supplier_id, user_id, purchase_number, "
                    + "total_amount, purchase_date) VALUES (?, ?, ?, ?, ?) RETURNING id, purchase_date";
            try (PreparedStatement ps = conn.prepareStatement(headerSql)) {
                ps.setInt(1, purchase.getSupplierId());
                ps.setInt(2, purchase.getUserId());
                ps.setString(3, purchase.getPurchaseNumber());
                ps.setBigDecimal(4, purchase.getTotalAmount());
                ps.setTimestamp(5, JdbcHelper.toTimestamp(purchase.getPurchaseDate()));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        purchase.setId(rs.getInt("id"));
                        purchase.setPurchaseDate(JdbcHelper.toLocalDateTime(rs.getTimestamp("purchase_date")));
                    }
                }
            }

            if (purchase.getDetails() != null && !purchase.getDetails().isEmpty()) {
                saveDetails(conn, purchase.getId(), purchase.getDetails());
            }
            return purchase;
        });
    }

    @Override
    public String generateNextPurchaseNumber(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        String prefix = "PUR-" + targetDate.format(NUMBER_DATE_FMT) + "-";
        String sql = "SELECT MAX(purchase_number) FROM purchases WHERE purchase_number LIKE ?";
        Optional<String> maxOpt = JdbcHelper.queryForObject("Membuat nomor transaksi pembelian", sql,
                ps -> ps.setString(1, prefix + "%"), rs -> rs.getString(1));

        int nextSeq = 1;
        if (maxOpt.isPresent()) {
            String maxCode = maxOpt.get();
            int lastDash = maxCode.lastIndexOf('-');
            if (lastDash >= 0 && lastDash + 1 < maxCode.length()) {
                try {
                    nextSeq = Integer.parseInt(maxCode.substring(lastDash + 1)) + 1;
                } catch (NumberFormatException ignored) {
                    nextSeq = 1;
                }
            }
        }
        return prefix + String.format("%04d", nextSeq);
    }

    private void saveDetails(Connection conn, int purchaseId, List<PurchaseDetail> details) throws SQLException {
        String sql = "INSERT INTO purchase_details (purchase_id, product_id, quantity, "
                + "purchase_price, subtotal) VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (PurchaseDetail detail : details) {
                detail.setPurchaseId(purchaseId);
                ps.setInt(1, purchaseId);
                ps.setInt(2, detail.getProductId());
                ps.setInt(3, detail.getQuantity());
                ps.setBigDecimal(4, detail.getPurchasePrice());
                ps.setBigDecimal(5, detail.getSubtotal());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        detail.setId(rs.getInt("id"));
                    }
                }
            }
        }
    }

    private Purchase mapHeaderRow(ResultSet rs) throws SQLException {
        return new Purchase(
                rs.getInt("id"),
                rs.getInt("supplier_id"),
                rs.getString("supplier_name"),
                rs.getInt("user_id"),
                rs.getString("admin_name"),
                rs.getString("purchase_number"),
                rs.getBigDecimal("total_amount"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("purchase_date"))
        );
    }

    private PurchaseDetail mapDetailRow(ResultSet rs) throws SQLException {
        return new PurchaseDetail(
                rs.getInt("id"),
                rs.getInt("purchase_id"),
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getInt("quantity"),
                rs.getBigDecimal("purchase_price"),
                rs.getBigDecimal("subtotal")
        );
    }
}
