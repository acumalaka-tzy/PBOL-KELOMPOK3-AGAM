package com.cafe.dao;

import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.ServiceType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk transaksi penjualan POS beserta detail item dan opsi pilihannya.
 */
public interface SaleDao {
    Optional<Sale> findById(int id);

    Optional<Sale> findBySaleNumber(String saleNumber);

    List<Sale> findAll();

    List<Sale> findRecent(int limit);

    List<Sale> search(LocalDate startDate, LocalDate endDate, ServiceType serviceType,
                      Integer userId, String keyword);

    List<SaleDetail> findDetailsBySaleId(int saleId);

    Sale save(Sale sale);

    void updateStatus(int saleId, String status);

    String generateNextSaleNumber(LocalDate date);
}
