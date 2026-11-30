package com.cafe.dao;

import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk kelompok pilihan dan nilai opsi menu produk.
 */
public interface ProductOptionDao {
    List<ProductOptionGroup> findGroupsByProductId(int productId);

    Optional<ProductOptionGroup> findGroupById(int groupId);

    ProductOptionGroup saveGroup(ProductOptionGroup group);

    void updateGroup(ProductOptionGroup group);

    void deleteGroupById(int groupId);

    List<ProductOptionValue> findValuesByGroupId(int groupId);

    Optional<ProductOptionValue> findValueById(int valueId);

    ProductOptionValue saveValue(ProductOptionValue value);

    void updateValue(ProductOptionValue value);

    void deleteValueById(int valueId);
}
