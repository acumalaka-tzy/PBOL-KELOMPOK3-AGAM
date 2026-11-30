package com.cafe.dao.jdbc;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.SaleDao;
import com.cafe.exception.DataAccessException;
import com.cafe.model.transaction.Payment;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.SaleDetailOption;
import com.cafe.model.transaction.ServiceType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi JDBC PostgreSQL untuk {@link SaleDao}.
 */
public class JdbcSaleDao implements SaleDao {
    private static final DateTimeFormatter NUMBER_DATE_FMT = DateTimeFormatter.BASIC_ISO_DATE;

    private static final String BASE_SALE_SELECT =
            "SELECT s.id, s.user_id, u.full_name AS cashier_name, s.sale_number, s.service_type, "
                    + "s.table_number, s.total_amount, s.status, s.sale_date, "
                    + "p.id AS pay_id, p.payment_method, p.amount_paid, p.change_amount, "
                    + "p.payment_status, p.payment_date "
                    + "FROM sales s "
                    + "JOIN users u ON s.user_id = u.id "
                    + "LEFT JOIN payments p ON p.sale_id = s.id";

    @Override
    public Optional<Sale> findById(int id) {
        String sql = BASE_SALE_SELECT + " WHERE s.id = ?";
        Optional<Sale> saleOpt = JdbcHelper.queryForObject("Mencari transaksi penjualan", sql,
                ps -> ps.setInt(1, id), this::mapSaleRow);
        saleOpt.ifPresent(sale -> sale.setDetails(findDetailsBySaleId(sale.getId())));
        return saleOpt;
    }

    @Override
    public Optional<Sale> findBySaleNumber(String saleNumber) {
        String sql = BASE_SALE_SELECT + " WHERE s.sale_number = ?";
        Optional<Sale> saleOpt = JdbcHelper.queryForObject("Mencari transaksi penjualan berdasarkan nomor", sql,
                ps -> ps.setString(1, saleNumber), this::mapSaleRow);
        saleOpt.ifPresent(sale -> sale.setDetails(findDetailsBySaleId(sale.getId())));
        return saleOpt;
    }

    @Override
    public List<Sale> findAll() {
        String sql = BASE_SALE_SELECT + " ORDER BY s.sale_date DESC, s.id DESC";
        return JdbcHelper.queryForList("Mengambil seluruh riwayat penjualan", sql, null, this::mapSaleRow);
    }

    @Override
    public List<Sale> findRecent(int limit) {
        int safeLimit = Math.max(1, limit);
        String sql = BASE_SALE_SELECT + " ORDER BY s.sale_date DESC, s.id DESC LIMIT ?";
        return JdbcHelper.queryForList("Mengambil transaksi penjualan terbaru", sql,
                ps -> ps.setInt(1, safeLimit), this::mapSaleRow);
    }

    @Override
    public List<Sale> search(LocalDate startDate, LocalDate endDate, ServiceType serviceType,
                             Integer userId, String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SALE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (startDate != null) {
            sql.append(" AND s.sale_date >= ?");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND s.sale_date < ?");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        if (serviceType != null) {
            sql.append(" AND s.service_type = ?");
            params.add(serviceType.name());
        }
        if (userId != null && userId > 0) {
            sql.append(" AND s.user_id = ?");
            params.add(userId);
        }
        if (keyword != null && !keyword.isBlank()) {
            String pattern = JdbcHelper.toLikePattern(keyword);
            sql.append(" AND (s.sale_number ILIKE ? ESCAPE '\\' OR u.full_name ILIKE ? ESCAPE '\\' "
                    + "OR COALESCE(s.table_number, '') ILIKE ? ESCAPE '\\')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY s.sale_date DESC, s.id DESC");

        return JdbcHelper.queryForList("Mencari dan memfilter penjualan", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, this::mapSaleRow);
    }

    @Override
    public List<SaleDetail> findDetailsBySaleId(int saleId) {
        String detailSql = "SELECT id, sale_id, product_id, product_name_snapshot, quantity, "
                + "unit_price_snapshot, subtotal "
                + "FROM sale_details WHERE sale_id = ? ORDER BY id ASC";
        List<SaleDetail> details = JdbcHelper.queryForList("Mengambil detail penjualan", detailSql,
                ps -> ps.setInt(1, saleId), this::mapDetailRow);

        if (details.isEmpty()) {
            return details;
        }

        Map<Integer, SaleDetail> byId = new LinkedHashMap<>();
        for (SaleDetail detail : details) {
            byId.put(detail.getId(), detail);
        }

        String optionSql = "SELECT sdo.id, sdo.sale_detail_id, sdo.option_value_id, "
                + "sdo.option_name_snapshot, sdo.additional_price_snapshot "
                + "FROM sale_detail_options sdo "
                + "JOIN sale_details sd ON sdo.sale_detail_id = sd.id "
                + "WHERE sd.sale_id = ? ORDER BY sdo.id ASC";
        JdbcHelper.queryForList("Mengambil opsi detail penjualan", optionSql,
                ps -> ps.setInt(1, saleId), rs -> {
                    SaleDetailOption opt = mapOptionRow(rs);
                    SaleDetail parent = byId.get(opt.getSaleDetailId());
                    if (parent != null) {
                        parent.getSelectedOptions().add(opt);
                    }
                    return opt;
                });

        return details;
    }

    @Override
    public Sale save(Sale sale) {
        return DatabaseConnection.executeInTransaction(conn -> {
            String headerSql = "INSERT INTO sales (user_id, sale_number, service_type, table_number, "
                    + "total_amount, status, sale_date) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id, sale_date";
            try (PreparedStatement ps = conn.prepareStatement(headerSql)) {
                ps.setInt(1, sale.getUserId());
                ps.setString(2, sale.getSaleNumber());
                ps.setString(3, sale.getServiceType().name());
                if (sale.getTableNumber() != null && !sale.getTableNumber().isBlank()) {
                    ps.setString(4, sale.getTableNumber().trim());
                } else {
                    ps.setNull(4, Types.VARCHAR);
                }
                ps.setBigDecimal(5, sale.getTotalAmount());
                ps.setString(6, sale.getStatus() != null ? sale.getStatus() : Sale.STATUS_COMPLETED);
                ps.setTimestamp(7, JdbcHelper.toTimestamp(sale.getSaleDate()));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        sale.setId(rs.getInt("id"));
                        sale.setSaleDate(JdbcHelper.toLocalDateTime(rs.getTimestamp("sale_date")));
                    }
                }
            }

            if (sale.getDetails() != null && !sale.getDetails().isEmpty()) {
                saveDetails(conn, sale.getId(), sale.getDetails());
            }

            return sale;
        });
    }

    @Override
    public void updateStatus(int saleId, String status) {
        String sql = "UPDATE sales SET status = ? WHERE id = ?";
        int affected = JdbcHelper.executeUpdate("Memperbarui status transaksi penjualan", sql, ps -> {
            ps.setString(1, status);
            ps.setInt(2, saleId);
        });
        if (affected == 0) {
            throw new DataAccessException("Transaksi penjualan dengan ID " + saleId + " tidak ditemukan.");
        }
    }

    @Override
    public String generateNextSaleNumber(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        String prefix = "TRX-" + targetDate.format(NUMBER_DATE_FMT) + "-";
        String sql = "SELECT MAX(sale_number) FROM sales WHERE sale_number LIKE ?";
        Optional<String> maxOpt = JdbcHelper.queryForObject("Membuat nomor transaksi penjualan", sql,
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

    private void saveDetails(Connection conn, int saleId, List<SaleDetail> details) throws SQLException {
        String detailSql = "INSERT INTO sale_details (sale_id, product_id, product_name_snapshot, "
                + "quantity, unit_price_snapshot, subtotal) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        String optSql = "INSERT INTO sale_detail_options (sale_detail_id, option_value_id, "
                + "option_name_snapshot, additional_price_snapshot) VALUES (?, ?, ?, ?) RETURNING id";

        try (PreparedStatement detailPs = conn.prepareStatement(detailSql);
             PreparedStatement optPs = conn.prepareStatement(optSql)) {
            for (SaleDetail detail : details) {
                detail.setSaleId(saleId);
                detailPs.setInt(1, saleId);
                detailPs.setInt(2, detail.getProductId());
                detailPs.setString(3, detail.getProductNameSnapshot());
                detailPs.setInt(4, detail.getQuantity());
                detailPs.setBigDecimal(5, detail.getUnitPriceSnapshot());
                detailPs.setBigDecimal(6, detail.getSubtotal());

                try (ResultSet rs = detailPs.executeQuery()) {
                    if (rs.next()) {
                        detail.setId(rs.getInt("id"));
                    }
                }

                if (detail.getSelectedOptions() != null) {
                    for (SaleDetailOption opt : detail.getSelectedOptions()) {
                        opt.setSaleDetailId(detail.getId());
                        optPs.setInt(1, detail.getId());
                        if (opt.getOptionValueId() != null) {
                            optPs.setInt(2, opt.getOptionValueId());
                        } else {
                            optPs.setNull(2, Types.INTEGER);
                        }
                        optPs.setString(3, opt.getOptionNameSnapshot());
                        optPs.setBigDecimal(4, opt.getAdditionalPriceSnapshot());
                        try (ResultSet optRs = optPs.executeQuery()) {
                            if (optRs.next()) {
                                opt.setId(optRs.getInt("id"));
                            }
                        }
                    }
                }
            }
        }
    }

    private Sale mapSaleRow(ResultSet rs) throws SQLException {
        Sale sale = new Sale(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("cashier_name"),
                rs.getString("sale_number"),
                ServiceType.fromString(rs.getString("service_type")),
                rs.getString("table_number"),
                rs.getBigDecimal("total_amount"),
                rs.getString("status"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("sale_date"))
        );

        int payId = rs.getInt("pay_id");
        if (!rs.wasNull()) {
            Payment payment = new Payment(
                    payId,
                    sale.getId(),
                    rs.getString("payment_method"),
                    rs.getBigDecimal("amount_paid"),
                    rs.getBigDecimal("change_amount"),
                    rs.getString("payment_status"),
                    JdbcHelper.toLocalDateTime(rs.getTimestamp("payment_date"))
            );
            sale.setPayment(payment);
        }
        return sale;
    }

    private SaleDetail mapDetailRow(ResultSet rs) throws SQLException {
        return new SaleDetail(
                rs.getInt("id"),
                rs.getInt("sale_id"),
                rs.getInt("product_id"),
                rs.getString("product_name_snapshot"),
                rs.getInt("quantity"),
                rs.getBigDecimal("unit_price_snapshot"),
                rs.getBigDecimal("subtotal")
        );
    }

    private SaleDetailOption mapOptionRow(ResultSet rs) throws SQLException {
        int rawOptValId = rs.getInt("option_value_id");
        Integer optValId = rs.wasNull() ? null : rawOptValId;
        return new SaleDetailOption(
                rs.getInt("id"),
                rs.getInt("sale_detail_id"),
                optValId,
                rs.getString("option_name_snapshot"),
                rs.getBigDecimal("additional_price_snapshot")
        );
    }
}
