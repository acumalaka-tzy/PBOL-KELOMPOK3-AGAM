package com.cafe.exception;

import java.math.BigDecimal;

/**
 * Dilempar ketika pembayaran tunai tidak valid, kurang dari total tagihan,
 * atau melanggar aturan satu pembayaran berhasil per penjualan (BR-10, BR-11).
 */
public class InvalidPaymentException extends CafeException {
    private final BigDecimal totalAmount;
    private final BigDecimal amountPaid;

    public InvalidPaymentException(String message) {
        this(null, null, message);
    }

    public InvalidPaymentException(BigDecimal totalAmount, BigDecimal amountPaid) {
        this(totalAmount, amountPaid, buildDefaultMessage(totalAmount, amountPaid));
    }

    public InvalidPaymentException(BigDecimal totalAmount, BigDecimal amountPaid, String message) {
        super(message);
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
    }

    private static String buildDefaultMessage(BigDecimal totalAmount, BigDecimal amountPaid) {
        long total = totalAmount != null ? totalAmount.longValue() : 0L;
        long paid = amountPaid != null ? amountPaid.longValue() : 0L;
        return "Uang diterima (Rp" + paid + ") kurang dari total tagihan (Rp" + total + ").";
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }
}
