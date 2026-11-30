package com.cafe.dao;

import com.cafe.model.transaction.Payment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk pembayaran tunai transaksi penjualan.
 */
public interface PaymentDao {
    Optional<Payment> findById(int id);

    Optional<Payment> findBySaleId(int saleId);

    List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate);

    Payment save(Payment payment);
}
