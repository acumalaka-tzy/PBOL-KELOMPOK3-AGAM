package com.cafe.model.report;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Baris laporan rekap pembelian stok dari supplier.
 */
public class PurchaseReportRow {
    private final int purchaseId;
    private final String purchaseNumber;
    private final LocalDateTime purchaseDate;
    private final String supplierName;
    private final String adminName;
    private final int totalItems;
    private final BigDecimal totalAmount;

    public PurchaseReportRow(int purchaseId, String purchaseNumber, LocalDateTime purchaseDate,
                             String supplierName, String adminName, int totalItems, BigDecimal totalAmount) {
        this.purchaseId = purchaseId;
        this.purchaseNumber = purchaseNumber;
        this.purchaseDate = purchaseDate;
        this.supplierName = supplierName;
        this.adminName = adminName;
        this.totalItems = totalItems;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    public int getPurchaseId() {
        return purchaseId;
    }

    public String getPurchaseNumber() {
        return purchaseNumber;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getAdminName() {
        return adminName;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
