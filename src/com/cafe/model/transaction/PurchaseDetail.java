package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;

/**
 * Detail item produk pada transaksi pembelian stok dari supplier.
 */
public class PurchaseDetail implements Identifiable {
    private int id;
    private int purchaseId;
    private int productId;
    private String productName;
    private int quantity;
    private BigDecimal purchasePrice;
    private BigDecimal subtotal;

    public PurchaseDetail() {
        this.purchasePrice = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public PurchaseDetail(int productId, int quantity, BigDecimal purchasePrice, BigDecimal subtotal) {
        this(0, 0, productId, null, quantity, purchasePrice, subtotal);
    }

    public PurchaseDetail(int id, int purchaseId, int productId, String productName,
                          int quantity, BigDecimal purchasePrice, BigDecimal subtotal) {
        this.id = id;
        this.purchaseId = purchaseId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice != null ? purchasePrice : BigDecimal.ZERO;
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(int purchaseId) {
        this.purchaseId = purchaseId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal calculateSubtotal() {
        BigDecimal price = purchasePrice != null ? purchasePrice : BigDecimal.ZERO;
        return price.multiply(BigDecimal.valueOf(Math.max(0, quantity)));
    }

    public BigDecimal recalculateSubtotal() {
        this.subtotal = calculateSubtotal();
        return this.subtotal;
    }

    @Override
    public String toString() {
        return "PurchaseDetail{productId=" + productId + ", qty=" + quantity
                + ", price=" + purchasePrice + ", subtotal=" + subtotal + "}";
    }
}
