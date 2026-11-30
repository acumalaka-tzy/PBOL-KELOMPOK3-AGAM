package com.cafe.service.transaction;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.PaymentDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Feature;
import com.cafe.model.transaction.Payment;
import com.cafe.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service pembayaran tunai untuk validasi uang diterima, perhitungan kembalian otomatis,
 * dan pencatatan satu pembayaran berhasil per transaksi penjualan (BR-10, BR-11).
 */
public class PaymentService {
    private final PaymentDao paymentDao;
    private final AuthService authService;

    public PaymentService(PaymentDao paymentDao, AuthService authService) {
        this.paymentDao = Objects.requireNonNull(paymentDao, "PaymentDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    /**
     * Memvalidasi total tagihan dan uang tunai yang diterima (BR-10).
     */
    public void validateCashPayment(BigDecimal totalAmount, BigDecimal amountPaid)
            throws ValidationException, InvalidPaymentException {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Total tagihan harus lebih dari 0.");
        }
        if (amountPaid == null) {
            throw new InvalidPaymentException(totalAmount, BigDecimal.ZERO,
                    "Nominal uang diterima wajib diisi.");
        }
        if (amountPaid.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPaymentException(totalAmount, amountPaid,
                    "Nominal uang diterima tidak boleh negatif.");
        }
        if (amountPaid.compareTo(totalAmount) < 0) {
            throw new InvalidPaymentException(totalAmount, amountPaid);
        }
    }

    /**
     * Menghitung kembalian secara otomatis setelah memvalidasi pembayaran tunai (BR-10, BR-11).
     */
    public BigDecimal calculateChange(BigDecimal totalAmount, BigDecimal amountPaid)
            throws ValidationException, InvalidPaymentException {
        validateCashPayment(totalAmount, amountPaid);
        return amountPaid.subtract(totalAmount);
    }

    /**
     * Memproses dan menyimpan pembayaran tunai berstatus PAID untuk satu transaksi penjualan.
     * Menjamin aturan 1:1 bahwa satu penjualan hanya memiliki satu pembayaran berhasil.
     */
    public Payment processCashPayment(int saleId, BigDecimal totalAmount, BigDecimal amountPaid)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, InvalidPaymentException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        ValidationUtil.requirePositiveId(saleId, "penjualan");

        BigDecimal changeAmount = calculateChange(totalAmount, amountPaid);

        if (paymentDao.findBySaleId(saleId).isPresent()) {
            throw new InvalidPaymentException(totalAmount, amountPaid,
                    "Transaksi penjualan dengan ID " + saleId + " sudah memiliki pembayaran.");
        }

        Payment payment = new Payment(saleId, amountPaid, changeAmount);
        payment.setPaymentMethod(Payment.METHOD_CASH);
        payment.setPaymentStatus(Payment.STATUS_PAID);
        return paymentDao.save(payment);
    }

    public Optional<Payment> getPaymentBySaleId(int saleId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        ValidationUtil.requirePositiveId(saleId, "penjualan");
        return paymentDao.findBySaleId(saleId);
    }

    public Payment getPaymentById(int paymentId)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        ValidationUtil.requirePositiveId(paymentId, "pembayaran");
        return paymentDao.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pembayaran dengan ID " + paymentId + " tidak ditemukan."));
    }

    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Tanggal mulai tidak boleh melebihi tanggal akhir.");
        }
        return paymentDao.findByDateRange(startDate, endDate);
    }
}
