package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Detail item produk terjual pada transaksi penjualan beserta snapshot harga dan opsi menu.
 */
public class SaleDetail implements Identifiable {
    private int id;
    private int saleId;
    private int productId;
    private String productNameSnapshot;
    private int quantity;
    private BigDecimal unitPriceSnapshot;
    private BigDecimal subtotal;
    private List<SaleDetailOption> selectedOptions;

    public SaleDetail() {
        this.unitPriceSnapshot = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
        this.selectedOptions = new ArrayList<>();
    }

    public SaleDetail(int productId, String productNameSnapshot, int quantity,
                      BigDecimal unitPriceSnapshot, BigDecimal subtotal) {
        this(0, 0, productId, productNameSnapshot, quantity, unitPriceSnapshot, subtotal);
    }

    public SaleDetail(int id, int saleId, int productId, String productNameSnapshot,
                      int quantity, BigDecimal unitPriceSnapshot, BigDecimal subtotal) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.quantity = quantity;
        this.unitPriceSnapshot = unitPriceSnapshot != null ? unitPriceSnapshot : BigDecimal.ZERO;
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
        this.selectedOptions = new ArrayList<>();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public void setProductNameSnapshot(String productNameSnapshot) {
        this.productNameSnapshot = productNameSnapshot;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPriceSnapshot() {
        return unitPriceSnapshot;
    }

    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) {
        this.unitPriceSnapshot = unitPriceSnapshot;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public List<SaleDetailOption> getSelectedOptions() {
        return selectedOptions;
    }

    public void setSelectedOptions(List<SaleDetailOption> selectedOptions) {
        this.selectedOptions = selectedOptions != null ? selectedOptions : new ArrayList<>();
    }

    public void addSelectedOption(SaleDetailOption option) {
        if (option != null) {
            this.selectedOptions.add(option);
        }
    }

    public BigDecimal getOptionsAdditionalPrice() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleDetailOption opt : selectedOptions) {
            if (opt.getAdditionalPriceSnapshot() != null) {
                total = total.add(opt.getAdditionalPriceSnapshot());
            }
        }
        return total;
    }

    public BigDecimal calculateSubtotal() {
        BigDecimal unit = unitPriceSnapshot != null ? unitPriceSnapshot : BigDecimal.ZERO;
        return unit.multiply(BigDecimal.valueOf(Math.max(0, quantity)));
    }

    public BigDecimal recalculateSubtotal() {
        this.subtotal = calculateSubtotal();
        return this.subtotal;
    }

    @Override
    public String toString() {
        return productNameSnapshot + " x" + quantity + " (" + subtotal + ")";
    }
}
