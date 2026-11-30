package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model pembayaran tunai untuk satu transaksi penjualan (relasi 1:1).
 */
public class Payment implements Identifiable {
    public static final String METHOD_CASH = "TUNAI";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_FAILED = "FAILED";

    private int id;
    private int saleId;
    private String paymentMethod;
    private BigDecimal amountPaid;
    private BigDecimal changeAmount;
    private String paymentStatus;
    private LocalDateTime paymentDate;

    public Payment() {
        this.paymentMethod = METHOD_CASH;
        this.amountPaid = BigDecimal.ZERO;
        this.changeAmount = BigDecimal.ZERO;
        this.paymentStatus = STATUS_PAID;
        this.paymentDate = LocalDateTime.now();
    }

    public Payment(int saleId, BigDecimal amountPaid, BigDecimal changeAmount) {
        this(0, saleId, METHOD_CASH, amountPaid, changeAmount, STATUS_PAID, LocalDateTime.now());
    }

    public Payment(int id, int saleId, String paymentMethod, BigDecimal amountPaid,
                   BigDecimal changeAmount, String paymentStatus, LocalDateTime paymentDate) {
        this.id = id;
        this.saleId = saleId;
        this.paymentMethod = paymentMethod != null ? paymentMethod : METHOD_CASH;
        this.amountPaid = amountPaid != null ? amountPaid : BigDecimal.ZERO;
        this.changeAmount = changeAmount != null ? changeAmount : BigDecimal.ZERO;
        this.paymentStatus = paymentStatus != null ? paymentStatus : STATUS_PAID;
        this.paymentDate = paymentDate != null ? paymentDate : LocalDateTime.now();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public boolean isPaid() {
        return STATUS_PAID.equalsIgnoreCase(paymentStatus);
    }

    @Override
    public String toString() {
        return "Payment{saleId=" + saleId + ", method=" + paymentMethod
                + ", paid=" + amountPaid + ", change=" + changeAmount + ", status=" + paymentStatus + "}";
    }
}
