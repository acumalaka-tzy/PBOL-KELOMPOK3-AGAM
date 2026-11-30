package com.cafe.dao;

import com.cafe.model.master.Product;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas produk.
 */
public interface ProductDao {
    Optional<Product> findById(int id);

    List<Product> findAll();

    List<Product> findByCategoryId(int categoryId);

    List<Product> findAvailable();

    List<Product> findLowStock();

    List<Product> search(String keyword, Integer categoryId, Boolean onlyAvailable);

    Product save(Product product);

    void update(Product product);

    void deleteById(int id);

    void updateAvailability(int productId, boolean available);

    boolean adjustStock(int productId, int delta);

    void updateStock(int productId, int newStock);

    boolean existsByNameInCategory(String name, int categoryId);

    boolean existsByNameInCategoryAndNotId(String name, int categoryId, int excludeId);

    boolean isReferencedInTransactions(int productId);
}
