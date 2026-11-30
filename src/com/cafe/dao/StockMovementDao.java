package com.cafe.dao;

import com.cafe.model.transaction.StockMovement;

import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak akses data untuk riwayat pergerakan stok produk.
 */
public interface StockMovementDao {
    List<StockMovement> findAll();

    List<StockMovement> findByProductId(int productId);

    List<StockMovement> search(LocalDate startDate, LocalDate endDate,
                               Integer productId, String movementType);

    StockMovement save(StockMovement movement);
}
