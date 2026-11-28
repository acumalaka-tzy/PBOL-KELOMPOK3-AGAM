package com.cafe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Header transaksi penjualan POS pada Warkop Agam Medan.
 */
public class Sale implements Identifiable {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private int id;
    private int userId;
    private String cashierName;
    private String saleNumber;
    private ServiceType serviceType;
    private String tableNumber;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime saleDate;
    private List<SaleDetail> details;
    private Payment payment;

    public Sale() {
        this.serviceType = ServiceType.DINE_IN;
        this.totalAmount = BigDecimal.ZERO;
        this.status = STATUS_COMPLETED;
        this.saleDate = LocalDateTime.now();
        this.details = new ArrayList<>();
    }

    public Sale(int userId, String saleNumber, ServiceType serviceType, String tableNumber,
                BigDecimal totalAmount, String status) {
        this(0, userId, null, saleNumber, serviceType, tableNumber, totalAmount, status, LocalDateTime.now());
    }

    public Sale(int id, int userId, String cashierName, String saleNumber, ServiceType serviceType,
                String tableNumber, BigDecimal totalAmount, String status, LocalDateTime saleDate) {
        this.id = id;
        this.userId = userId;
        this.cashierName = cashierName;
        this.saleNumber = saleNumber;
        this.serviceType = serviceType != null ? serviceType : ServiceType.DINE_IN;
        this.tableNumber = tableNumber;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.status = status != null ? status : STATUS_COMPLETED;
        this.saleDate = saleDate != null ? saleDate : LocalDateTime.now();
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

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public String getSaleNumber() {
        return saleNumber;
    }

    public void setSaleNumber(String saleNumber) {
        this.saleNumber = saleNumber;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }

    public List<SaleDetail> getDetails() {
        return details;
    }

    public void setDetails(List<SaleDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}
