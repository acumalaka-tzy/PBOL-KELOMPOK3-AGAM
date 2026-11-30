package com.cafe.dao;

import com.cafe.model.report.DashboardSummary;
import com.cafe.model.master.Product;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.report.TopProductReportRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak akses data untuk ringkasan dashboard dan laporan operasional kafe.
 */
public interface ReportDao {
    DashboardSummary getDashboardSummary(LocalDate date);

    List<SalesReportRow> getDailySalesReport(LocalDate startDate, LocalDate endDate, Integer categoryId);

    List<SalesReportRow> getMonthlySalesReport(int year, Integer categoryId);

    List<TopProductReportRow> getTopSellingProducts(LocalDate startDate, LocalDate endDate,
                                                    Integer categoryId, int limit);

    List<PurchaseReportRow> getPurchaseReport(LocalDate startDate, LocalDate endDate, Integer supplierId);

    List<Product> getLowStockReport();

    BigDecimal getTotalRevenue(LocalDate startDate, LocalDate endDate, Integer categoryId);

    int getTotalTransactionCount(LocalDate startDate, LocalDate endDate);
}
