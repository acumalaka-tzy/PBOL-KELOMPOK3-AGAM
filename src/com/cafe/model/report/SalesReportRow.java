package com.cafe.model.report;

import java.math.BigDecimal;

/**
 * Baris laporan rekapitulasi penjualan (harian atau bulanan).
 */
public class SalesReportRow {
    private final String periodLabel;
    private final int transactionCount;
    private final BigDecimal totalRevenue;

    public SalesReportRow(String periodLabel, int transactionCount, BigDecimal totalRevenue) {
        this.periodLabel = periodLabel;
        this.transactionCount = transactionCount;
        this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
