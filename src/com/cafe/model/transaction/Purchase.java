package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Header transaksi pembelian stok dari supplier.
 */
public class Purchase implements Identifiable {
    private int id;
    private int supplierId;
    private String supplierName;
    private int userId;
    private String adminName;
    private String purchaseNumber;
    private BigDecimal totalAmount;
    private LocalDateTime purchaseDate;
    private List<PurchaseDetail> details;

    public Purchase() {
        this.totalAmount = BigDecimal.ZERO;
        this.purchaseDate = LocalDateTime.now();
        this.details = new ArrayList<>();
    }

    public Purchase(int supplierId, int userId, String purchaseNumber, BigDecimal totalAmount) {
        this(0, supplierId, null, userId, null, purchaseNumber, totalAmount, LocalDateTime.now());
    }

    public Purchase(int id, int supplierId, String supplierName, int userId, String adminName,
                    String purchaseNumber, BigDecimal totalAmount, LocalDateTime purchaseDate) {
        this.id = id;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.userId = userId;
        this.adminName = adminName;
        this.purchaseNumber = purchaseNumber;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.purchaseDate = purchaseDate != null ? purchaseDate : LocalDateTime.now();
        this.details = new ArrayList<>();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getPurchaseNumber() {
        return purchaseNumber;
    }

    public void setPurchaseNumber(String purchaseNumber) {
        this.purchaseNumber = purchaseNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public List<PurchaseDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PurchaseDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    public void addDetail(PurchaseDetail detail) {
        if (detail != null) {
            this.details.add(detail);
            recalculateTotal();
        }
    }

    public BigDecimal recalculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (PurchaseDetail detail : details) {
            total = total.add(detail.calculateSubtotal());
        }
        this.totalAmount = total;
        return this.totalAmount;
    }

    public int getTotalQuantity() {
        int totalQty = 0;
        for (PurchaseDetail detail : details) {
            totalQty += detail.getQuantity();
        }
        return totalQty;
    }

    @Override
    public String toString() {
        return "Purchase{" + purchaseNumber + ", supplierId=" + supplierId + ", total=" + totalAmount + "}";
    }
}
