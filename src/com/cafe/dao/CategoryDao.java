package com.cafe.dao;

import com.cafe.model.master.Category;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas kategori produk.
 */
public interface CategoryDao {
    Optional<Category> findById(int id);

    Optional<Category> findByName(String name);

    List<Category> findAll();

    List<Category> search(String keyword);

    Category save(Category category);

    void update(Category category);

    void deleteById(int id);

    boolean existsByName(String name);

    boolean existsByNameAndNotId(String name, int excludeId);

    boolean isUsedByProducts(int categoryId);
}
