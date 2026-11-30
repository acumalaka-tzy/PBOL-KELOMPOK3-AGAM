package com.cafe.dao;

import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk transaksi pembelian stok dari supplier.
 */
public interface PurchaseDao {
    Optional<Purchase> findById(int id);

    Optional<Purchase> findByPurchaseNumber(String purchaseNumber);

    List<Purchase> findAll();

    List<Purchase> search(LocalDate startDate, LocalDate endDate, Integer supplierId, String keyword);

    List<PurchaseDetail> findDetailsByPurchaseId(int purchaseId);

    Purchase save(Purchase purchase);

    String generateNextPurchaseNumber(LocalDate date);
}
