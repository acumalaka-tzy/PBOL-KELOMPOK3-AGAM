package com.cafe.model.transaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Pengelola keranjang belanja POS sementara berbasis {@link ArrayList}.
 * Mendukung penambahan item dengan snapshot opsi menu, penggabungan item identik,
 * pembaruan kuantitas, penghapusan item, dan perhitungan total otomatis.
 */
public class ShoppingCart {
    private final List<SaleDetail> items;
    private ServiceType serviceType;
    private String tableNumber;

    public ShoppingCart() {
        this(ServiceType.DINE_IN, null);
    }

    public ShoppingCart(ServiceType serviceType, String tableNumber) {
        this.items = new ArrayList<>();
        this.serviceType = serviceType != null ? serviceType : ServiceType.DINE_IN;
        this.tableNumber = tableNumber;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType != null ? serviceType : ServiceType.DINE_IN;
        if (this.serviceType == ServiceType.TAKEAWAY) {
            this.tableNumber = null;
        }
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = (tableNumber != null && !tableNumber.isBlank()) ? tableNumber.trim() : null;
    }

    public List<SaleDetail> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<SaleDetail> toSaleDetailList() {
        List<SaleDetail> copy = new ArrayList<>(items.size());
        for (SaleDetail item : items) {
            SaleDetail cloned = new SaleDetail(
                    item.getProductId(),
                    item.getProductNameSnapshot(),
                    item.getQuantity(),
                    item.getUnitPriceSnapshot(),
                    item.calculateSubtotal()
            );
            List<SaleDetailOption> clonedOptions = new ArrayList<>();
            for (SaleDetailOption opt : item.getSelectedOptions()) {
                clonedOptions.add(new SaleDetailOption(
                        opt.getOptionValueId(),
                        opt.getOptionNameSnapshot(),
                        opt.getAdditionalPriceSnapshot()
                ));
            }
            cloned.setSelectedOptions(clonedOptions);
            copy.add(cloned);
        }
        return copy;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        return items.size();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (SaleDetail item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public int getTotalQuantityForProduct(int productId) {
        int total = 0;
        for (SaleDetail item : items) {
            if (item.getProductId() == productId) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleDetail item : items) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }

    /**
     * Menambahkan item ke keranjang. Jika produk dengan kombinasi opsi yang sama sudah ada,
     * kuantitas akan digabungkan dan subtotal dihitung ulang.
     */
    public SaleDetail addItem(SaleDetail newItem) {
        if (newItem == null) {
            throw new IllegalArgumentException("Item keranjang tidak boleh null.");
        }
        String newKey = buildItemKey(newItem);
        for (SaleDetail existing : items) {
            if (buildItemKey(existing).equals(newKey)) {
                existing.setQuantity(existing.getQuantity() + newItem.getQuantity());
                existing.recalculateSubtotal();
                return existing;
            }
        }
        newItem.recalculateSubtotal();
        items.add(newItem);
        return newItem;
    }

    public SaleDetail updateItemQuantity(int index, int newQuantity) {
        validateIndex(index);
        if (newQuantity <= 0) {
            return items.remove(index);
        }
        SaleDetail item = items.get(index);
        item.setQuantity(newQuantity);
        item.recalculateSubtotal();
        return item;
    }

    public SaleDetail removeItem(int index) {
        validateIndex(index);
        return items.remove(index);
    }

    public void clear() {
        items.clear();
        this.tableNumber = null;
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IndexOutOfBoundsException("Indeks item keranjang tidak valid: " + index);
        }
    }

    private String buildItemKey(SaleDetail detail) {
        StringBuilder key = new StringBuilder();
        key.append(detail.getProductId()).append('|');
        List<SaleDetailOption> options = new ArrayList<>(detail.getSelectedOptions());
        options.sort(Comparator.comparing(
                opt -> opt.getOptionValueId() != null ? opt.getOptionValueId() : -1));
        for (SaleDetailOption opt : options) {
            key.append(opt.getOptionValueId() != null ? opt.getOptionValueId() : opt.getOptionNameSnapshot())
                    .append(':');
        }
        return key.toString();
    }
}
