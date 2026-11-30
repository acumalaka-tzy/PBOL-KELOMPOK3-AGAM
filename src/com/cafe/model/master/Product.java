package com.cafe.model.master;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model produk/menu kafe beserta harga, stok, ketersediaan, dan kelompok pilihan menu.
 */
public class Product implements Identifiable {
    private int id;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private int minStock;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ProductOptionGroup> optionGroups;

    public Product() {
        this.price = BigDecimal.ZERO;
        this.available = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.optionGroups = new ArrayList<>();
    }

    public Product(int categoryId, String name, String description, BigDecimal price,
                   int stock, int minStock, boolean available) {
        this(0, categoryId, null, name, description, price, stock, minStock, available,
                LocalDateTime.now(), LocalDateTime.now());
    }

    public Product(int id, int categoryId, String categoryName, String name, String description,
                   BigDecimal price, int stock, int minStock, boolean available,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.name = name;
        this.description = description;
        this.price = price != null ? price : BigDecimal.ZERO;
        this.stock = stock;
        this.minStock = minStock;
        this.available = available;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.optionGroups = new ArrayList<>();
    }

    public boolean isLowStock() {
        return stock <= minStock;
    }

    /**
     * Menghitung harga akhir produk dengan menjumlahkan harga dasar dan biaya tambahan opsi yang dipilih.
     */
    public BigDecimal calculatePriceWithOptions(List<ProductOptionValue> selectedOptions) {
        BigDecimal total = price != null ? price : BigDecimal.ZERO;
        if (selectedOptions != null) {
            for (ProductOptionValue option : selectedOptions) {
                if (option != null && option.getAdditionalPrice() != null) {
                    total = total.add(option.getAdditionalPrice());
                }
            }
        }
        return total;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ProductOptionGroup> getOptionGroups() {
        return optionGroups;
    }

    public void setOptionGroups(List<ProductOptionGroup> optionGroups) {
        this.optionGroups = optionGroups != null ? optionGroups : new ArrayList<>();
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
