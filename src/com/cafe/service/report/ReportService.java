package com.cafe.service.report;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.ReportDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.report.DashboardSummary;
import com.cafe.model.contract.Exportable;
import com.cafe.model.user.Feature;
import com.cafe.model.master.Product;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.report.ReportDocument;
import com.cafe.model.transaction.Sale;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.report.TopProductReportRow;
import com.cafe.util.FormatUtil;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service laporan operasional (dashboard, omzet harian/bulanan, produk terlaris,
 * rekap pembelian, stok menipis) serta ekspor laporan ke format CSV dan TXT
 * menggunakan kontrak {@link Exportable}.
 */
public class ReportService {
    private static final int DEFAULT_TOP_PRODUCT_LIMIT = 10;

    private final ReportDao reportDao;
    private final AuthService authService;

    public ReportService(ReportDao reportDao, AuthService authService) {
        this.reportDao = Objects.requireNonNull(reportDao, "ReportDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    // --- Ringkasan Dashboard (Admin & Kasir) ---

    public DashboardSummary getDashboardSummary(LocalDate date)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.DASHBOARD);
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return reportDao.getDashboardSummary(targetDate);
    }

    // --- Laporan Operasional (Khusus Admin) ---

    public List<SalesReportRow> getDailySalesReport(LocalDate startDate, LocalDate endDate, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        validateDateRange(startDate, endDate);
        return reportDao.getDailySalesReport(startDate, endDate, categoryId);
    }

    public List<SalesReportRow> getMonthlySalesReport(int year, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        if (year < 2000 || year > 2100) {
            throw new ValidationException("Tahun laporan tidak valid: " + year);
        }
        return reportDao.getMonthlySalesReport(year, categoryId);
    }

    public List<TopProductReportRow> getTopSellingProducts(LocalDate startDate, LocalDate endDate,
                                                           Integer categoryId, int limit)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        validateDateRange(startDate, endDate);
        int safeLimit = limit > 0 ? limit : DEFAULT_TOP_PRODUCT_LIMIT;
        return reportDao.getTopSellingProducts(startDate, endDate, categoryId, safeLimit);
    }

    public List<PurchaseReportRow> getPurchaseReport(LocalDate startDate, LocalDate endDate, Integer supplierId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        validateDateRange(startDate, endDate);
        return reportDao.getPurchaseReport(startDate, endDate, supplierId);
    }

    public List<Product> getLowStockReport()
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getLowStockReport();
    }

    public BigDecimal getTotalRevenue(LocalDate startDate, LocalDate endDate, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        validateDateRange(startDate, endDate);
        BigDecimal total = reportDao.getTotalRevenue(startDate, endDate, categoryId);
        return total != null ? total : BigDecimal.ZERO;
    }

    public int getTotalTransactionCount(LocalDate startDate, LocalDate endDate)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        validateDateRange(startDate, endDate);
        return reportDao.getTotalTransactionCount(startDate, endDate);
    }

    // --- Pembuatan Dokumen Laporan (Exportable) ---

    public ReportDocument buildSalesHistoryDocument(List<Sale> sales, LocalDate startDate, LocalDate endDate) {
        String[] headers = {"No. Transaksi", "Tanggal", "Kasir", "Layanan", "Meja", "Total", "Status"};
        List<String[]> rows = new ArrayList<>();
        if (sales != null) {
            for (Sale s : sales) {
                rows.add(new String[]{
                        s.getSaleNumber(),
                        FormatUtil.formatDateTime(s.getSaleDate()),
                        s.getCashierName() != null ? s.getCashierName() : "-",
                        s.getServiceType() != null ? s.getServiceType().getDisplayName() : "-",
                        s.getTableNumber() != null ? s.getTableNumber() : "-",
                        FormatUtil.formatRupiah(s.getTotalAmount()),
                        s.getStatus()
                });
            }
        }
        return new ReportDocument("Riwayat Penjualan", buildPeriodSubtitle(startDate, endDate), headers, rows);
    }

    public ReportDocument buildDailySalesDocument(List<SalesReportRow> data, LocalDate startDate, LocalDate endDate) {
        String[] headers = {"Periode", "Jumlah Transaksi", "Total Omzet"};
        List<String[]> rows = new ArrayList<>();
        if (data != null) {
            for (SalesReportRow row : data) {
                rows.add(new String[]{
                        row.getPeriodLabel(),
                        String.valueOf(row.getTransactionCount()),
                        FormatUtil.formatRupiah(row.getTotalRevenue())
                });
            }
        }
        return new ReportDocument("Laporan Penjualan Harian", buildPeriodSubtitle(startDate, endDate), headers, rows);
    }

    public ReportDocument buildMonthlySalesDocument(List<SalesReportRow> data, int year) {
        String[] headers = {"Bulan", "Jumlah Transaksi", "Total Omzet"};
        List<String[]> rows = new ArrayList<>();
        if (data != null) {
            for (SalesReportRow row : data) {
                rows.add(new String[]{
                        row.getPeriodLabel(),
                        String.valueOf(row.getTransactionCount()),
                        FormatUtil.formatRupiah(row.getTotalRevenue())
                });
            }
        }
        return new ReportDocument("Laporan Penjualan Bulanan", "Tahun: " + year, headers, rows);
    }

    public ReportDocument buildTopProductsDocument(List<TopProductReportRow> data,
                                                   LocalDate startDate, LocalDate endDate) {
        String[] headers = {"Menu", "Kategori", "Qty Terjual", "Total Omzet"};
        List<String[]> rows = new ArrayList<>();
        if (data != null) {
            for (TopProductReportRow row : data) {
                rows.add(new String[]{
                        row.getProductName(),
                        row.getCategoryName(),
                        String.valueOf(row.getTotalQuantitySold()),
                        FormatUtil.formatRupiah(row.getTotalRevenue())
                });
            }
        }
        return new ReportDocument("Laporan Produk Terlaris", buildPeriodSubtitle(startDate, endDate), headers, rows);
    }

    public ReportDocument buildPurchaseReportDocument(List<PurchaseReportRow> data,
                                                      LocalDate startDate, LocalDate endDate) {
        String[] headers = {"No. Pembelian", "Tanggal", "Supplier", "Admin", "Total Item", "Total Biaya"};
        List<String[]> rows = new ArrayList<>();
        if (data != null) {
            for (PurchaseReportRow row : data) {
                rows.add(new String[]{
                        row.getPurchaseNumber(),
                        FormatUtil.formatDateTime(row.getPurchaseDate()),
                        row.getSupplierName(),
                        row.getAdminName(),
                        String.valueOf(row.getTotalItems()),
                        FormatUtil.formatRupiah(row.getTotalAmount())
                });
            }
        }
        return new ReportDocument("Laporan Pembelian Stok", buildPeriodSubtitle(startDate, endDate), headers, rows);
    }

    public ReportDocument buildLowStockDocument(List<Product> products) {
        String[] headers = {"Menu", "Kategori", "Stok Saat Ini", "Stok Minimum", "Status"};
        List<String[]> rows = new ArrayList<>();
        if (products != null) {
            for (Product p : products) {
                rows.add(new String[]{
                        p.getName(),
                        p.getCategoryName() != null ? p.getCategoryName() : "-",
                        String.valueOf(p.getStock()),
                        String.valueOf(p.getMinStock()),
                        p.getStock() == 0 ? "HABIS" : "MENIPIS"
                });
            }
        }
        return new ReportDocument("Laporan Stok Menipis", "Per tanggal: " + FormatUtil.formatDate(LocalDate.now()),
                headers, rows);
    }

    // --- Ekspor File CSV & TXT ---

    public void exportToCsv(Exportable document, Path targetFile)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, IOException {
        export(document, targetFile, true);
    }

    public void exportToTxt(Exportable document, Path targetFile)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, IOException {
        export(document, targetFile, false);
    }

    public void export(Exportable document, Path targetFile, boolean asCsv)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, IOException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        if (document == null) {
            throw new ValidationException("Dokumen laporan yang akan diekspor tidak boleh null.");
        }
        if (targetFile == null) {
            throw new ValidationException("Lokasi file ekspor wajib ditentukan.");
        }

        String content = asCsv ? document.toCsv() : document.toPlainText();
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write(content);
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) throws ValidationException {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Tanggal mulai tidak boleh melebihi tanggal akhir.");
        }
    }

    private String buildPeriodSubtitle(LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return "Periode: Semua tanggal";
        }
        return "Periode: " + FormatUtil.formatDate(startDate) + " s/d " + FormatUtil.formatDate(endDate);
    }
}
