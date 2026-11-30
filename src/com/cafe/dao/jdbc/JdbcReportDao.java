package com.cafe.dao.jdbc;

import com.cafe.dao.ProductDao;
import com.cafe.dao.ReportDao;
import com.cafe.dao.SaleDao;
import com.cafe.model.report.DashboardSummary;
import com.cafe.model.master.Product;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.transaction.Sale;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.report.TopProductReportRow;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC PostgreSQL untuk {@link ReportDao}.
 */
public class JdbcReportDao implements ReportDao {
    private static final int DEFAULT_RECENT_SALES_LIMIT = 10;

    private final ProductDao productDao;
    private final SaleDao saleDao;

    public JdbcReportDao() {
        this(new JdbcProductDao(), new JdbcSaleDao());
    }

    public JdbcReportDao(ProductDao productDao, SaleDao saleDao) {
        this.productDao = productDao;
        this.saleDao = saleDao;
    }

    @Override
    public DashboardSummary getDashboardSummary(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        BigDecimal todayRevenue = getTotalRevenue(targetDate, targetDate, null);
        int todayTransactions = getTotalTransactionCount(targetDate, targetDate);

        int totalProducts = JdbcHelper.queryForObject(
                "Menghitung jumlah produk",
                "SELECT COUNT(*) FROM products",
                null,
                rs -> rs.getInt(1)
        ).orElse(0);

        List<Product> lowStockProducts = productDao.findLowStock();
        List<Sale> recentSales = saleDao.findRecent(DEFAULT_RECENT_SALES_LIMIT);

        return new DashboardSummary(
                todayRevenue,
                todayTransactions,
                totalProducts,
                lowStockProducts.size(),
                lowStockProducts,
                recentSales
        );
    }

    @Override
    public List<SalesReportRow> getDailySalesReport(LocalDate startDate, LocalDate endDate, Integer categoryId) {
        return querySalesReportByPeriod("TO_CHAR(s.sale_date, 'YYYY-MM-DD')", "DESC",
                startDate, endDate, categoryId, "Mengambil laporan penjualan harian");
    }

    @Override
    public List<SalesReportRow> getMonthlySalesReport(int year, Integer categoryId) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return querySalesReportByPeriod("TO_CHAR(s.sale_date, 'YYYY-MM')", "ASC",
                start, end, categoryId, "Mengambil laporan penjualan bulanan");
    }

    private List<SalesReportRow> querySalesReportByPeriod(String periodExpr, String orderDir,
                                                            LocalDate startDate, LocalDate endDate,
                                                            Integer categoryId, String operation) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        if (categoryId != null && categoryId > 0) {
            sql.append("SELECT ").append(periodExpr).append(" AS period_label, ")
                    .append("COUNT(DISTINCT s.id) AS tx_count, ")
                    .append("COALESCE(SUM(sd.subtotal), 0) AS total_revenue ")
                    .append("FROM sales s ")
                    .append("JOIN sale_details sd ON sd.sale_id = s.id ")
                    .append("JOIN products p ON sd.product_id = p.id ")
                    .append("WHERE s.status = 'COMPLETED' AND p.category_id = ?");
            params.add(categoryId);
        } else {
            sql.append("SELECT ").append(periodExpr).append(" AS period_label, ")
                    .append("COUNT(s.id) AS tx_count, ")
                    .append("COALESCE(SUM(s.total_amount), 0) AS total_revenue ")
                    .append("FROM sales s ")
                    .append("WHERE s.status = 'COMPLETED'");
        }

        appendDateBounds(sql, params, "s.sale_date", startDate, endDate);
        sql.append(" GROUP BY ").append(periodExpr).append(" ORDER BY period_label ").append(orderDir);

        return JdbcHelper.queryForList(operation, sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, rs -> new SalesReportRow(
                rs.getString("period_label"),
                rs.getInt("tx_count"),
                rs.getBigDecimal("total_revenue")
        ));
    }

    @Override
    public List<TopProductReportRow> getTopSellingProducts(LocalDate startDate, LocalDate endDate,
                                                           Integer categoryId, int limit) {
        int safeLimit = Math.max(1, limit);
        StringBuilder sql = new StringBuilder(
                "SELECT p.id AS product_id, p.name AS product_name, c.name AS category_name, "
                        + "COALESCE(SUM(sd.quantity), 0) AS total_qty, "
                        + "COALESCE(SUM(sd.subtotal), 0) AS total_revenue "
                        + "FROM sale_details sd "
                        + "JOIN sales s ON sd.sale_id = s.id "
                        + "JOIN products p ON sd.product_id = p.id "
                        + "JOIN categories c ON p.category_id = c.id "
                        + "WHERE s.status = 'COMPLETED'");
        List<Object> params = new ArrayList<>();

        appendDateBounds(sql, params, "s.sale_date", startDate, endDate);
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }

        sql.append(" GROUP BY p.id, p.name, c.name ")
                .append("ORDER BY total_qty DESC, total_revenue DESC LIMIT ?");
        params.add(safeLimit);

        return JdbcHelper.queryForList("Mengambil laporan produk terlaris", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, rs -> new TopProductReportRow(
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getString("category_name"),
                rs.getInt("total_qty"),
                rs.getBigDecimal("total_revenue")
        ));
    }

    @Override
    public List<PurchaseReportRow> getPurchaseReport(LocalDate startDate, LocalDate endDate, Integer supplierId) {
        StringBuilder sql = new StringBuilder(
                "SELECT pu.id, pu.purchase_number, pu.purchase_date, s.name AS supplier_name, "
                        + "u.full_name AS admin_name, COALESCE(SUM(pd.quantity), 0) AS total_items, "
                        + "pu.total_amount "
                        + "FROM purchases pu "
                        + "JOIN suppliers s ON pu.supplier_id = s.id "
                        + "JOIN users u ON pu.user_id = u.id "
                        + "LEFT JOIN purchase_details pd ON pd.purchase_id = pu.id "
                        + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        appendDateBounds(sql, params, "pu.purchase_date", startDate, endDate);
        if (supplierId != null && supplierId > 0) {
            sql.append(" AND pu.supplier_id = ?");
            params.add(supplierId);
        }

        sql.append(" GROUP BY pu.id, pu.purchase_number, pu.purchase_date, s.name, u.full_name, pu.total_amount ")
                .append("ORDER BY pu.purchase_date DESC, pu.id DESC");

        return JdbcHelper.queryForList("Mengambil laporan rekap pembelian", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, rs -> new PurchaseReportRow(
                rs.getInt("id"),
                rs.getString("purchase_number"),
                JdbcHelper.toLocalDateTime(rs.getTimestamp("purchase_date")),
                rs.getString("supplier_name"),
                rs.getString("admin_name"),
                rs.getInt("total_items"),
                rs.getBigDecimal("total_amount")
        ));
    }

    @Override
    public List<Product> getLowStockReport() {
        return productDao.findLowStock();
    }

    @Override
    public BigDecimal getTotalRevenue(LocalDate startDate, LocalDate endDate, Integer categoryId) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        if (categoryId != null && categoryId > 0) {
            sql.append("SELECT COALESCE(SUM(sd.subtotal), 0) ")
                    .append("FROM sales s ")
                    .append("JOIN sale_details sd ON sd.sale_id = s.id ")
                    .append("JOIN products p ON sd.product_id = p.id ")
                    .append("WHERE s.status = 'COMPLETED' AND p.category_id = ?");
            params.add(categoryId);
        } else {
            sql.append("SELECT COALESCE(SUM(s.total_amount), 0) ")
                    .append("FROM sales s ")
                    .append("WHERE s.status = 'COMPLETED'");
        }

        appendDateBounds(sql, params, "s.sale_date", startDate, endDate);

        return JdbcHelper.queryForObject("Menghitung total omzet", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, rs -> rs.getBigDecimal(1)).orElse(BigDecimal.ZERO);
    }

    @Override
    public int getTotalTransactionCount(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sales WHERE status = 'COMPLETED'");
        List<Object> params = new ArrayList<>();
        appendDateBounds(sql, params, "sale_date", startDate, endDate);

        return JdbcHelper.queryForObject("Menghitung jumlah transaksi", sql.toString(), ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        }, rs -> rs.getInt(1)).orElse(0);
    }

    private void appendDateBounds(StringBuilder sql, List<Object> params, String column,
                                  LocalDate startDate, LocalDate endDate) {
        if (startDate != null) {
            sql.append(" AND ").append(column).append(" >= ?");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND ").append(column).append(" < ?");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
    }
}
