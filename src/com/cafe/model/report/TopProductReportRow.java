package com.cafe.model.report;

import java.math.BigDecimal;

/**
 * Baris laporan produk terlaris berdasarkan kuantitas dan total omzet.
 */
public class TopProductReportRow {
    private final int productId;
    private final String productName;
    private final String categoryName;
    private final int totalQuantitySold;
    private final BigDecimal totalRevenue;

    public TopProductReportRow(int productId, String productName, String categoryName,
                               int totalQuantitySold, BigDecimal totalRevenue) {
        this.productId = productId;
        this.productName = productName;
        this.categoryName = categoryName;
        this.totalQuantitySold = totalQuantitySold;
        this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getTotalQuantitySold() {
        return totalQuantitySold;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
