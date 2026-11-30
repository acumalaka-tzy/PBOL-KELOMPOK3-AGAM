package com.cafe.dao;

import com.cafe.model.master.Supplier;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas supplier.
 */
public interface SupplierDao {
    Optional<Supplier> findById(int id);

    List<Supplier> findAll();

    List<Supplier> search(String keyword);

    Supplier save(Supplier supplier);

    void update(Supplier supplier);

    void deleteById(int id);

    boolean existsByName(String name);

    boolean existsByNameAndNotId(String name, int excludeId);

    boolean hasPurchases(int supplierId);
}
