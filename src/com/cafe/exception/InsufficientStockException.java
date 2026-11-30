package com.cafe.exception;

/**
 * Dilempar ketika stok produk tidak mencukupi untuk memenuhi kuantitas penjualan
 * atau ketika penyesuaian stok akan menyebabkan stok menjadi negatif (BR-05, BR-06, BR-07).
 */
public class InsufficientStockException extends CafeException {
    private final int productId;
    private final String productName;
    private final int requestedQuantity;
    private final int availableStock;

    public InsufficientStockException(String message) {
        this(0, null, 0, 0, message);
    }

    public InsufficientStockException(String productName, int requestedQuantity, int availableStock) {
        this(0, productName, requestedQuantity, availableStock,
                buildDefaultMessage(productName, requestedQuantity, availableStock));
    }

    public InsufficientStockException(int productId, String productName, int requestedQuantity, int availableStock) {
        this(productId, productName, requestedQuantity, availableStock,
                buildDefaultMessage(productName, requestedQuantity, availableStock));
    }

    public InsufficientStockException(int productId, String productName, int requestedQuantity,
                                      int availableStock, String message) {
        super(message);
        this.productId = productId;
        this.productName = productName;
        this.requestedQuantity = requestedQuantity;
        this.availableStock = availableStock;
    }

    private static String buildDefaultMessage(String productName, int requestedQuantity, int availableStock) {
        String name = (productName != null && !productName.isBlank()) ? "'" + productName + "'" : "produk";
        return "Stok " + name + " tidak mencukupi (diminta: " + requestedQuantity
                + ", tersedia: " + availableStock + ").";
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public int getAvailableStock() {
        return availableStock;
    }
}
