package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.time.LocalDateTime;

/**
 * Catatan riwayat perubahan stok produk (masuk, keluar, atau penyesuaian).
 */
public class StockMovement implements Identifiable {
    public static final String TYPE_IN = "IN";
    public static final String TYPE_OUT = "OUT";
    public static final String TYPE_ADJUSTMENT = "ADJUSTMENT";

    public static final String REF_SALE = "SALE";
    public static final String REF_PURCHASE = "PURCHASE";
    public static final String REF_ADJUSTMENT = "ADJUSTMENT";
    public static final String REF_INITIAL = "INITIAL";

    private int id;
    private int productId;
    private String productName;
    private int userId;
    private String userName;
    private String movementType;
    private int quantity;
    private String referenceType;
    private Integer referenceId;
    private String notes;
    private LocalDateTime createdAt;

    public StockMovement() {
        this.notes = "";
        this.createdAt = LocalDateTime.now();
    }

    public StockMovement(int productId, int userId, String movementType, int quantity,
                         String referenceType, Integer referenceId, String notes) {
        this(0, productId, null, userId, null, movementType, quantity, referenceType,
                referenceId, notes, LocalDateTime.now());
    }

    public StockMovement(int id, int productId, String productName, int userId, String userName,
                         String movementType, int quantity, String referenceType,
                         Integer referenceId, String notes, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.userId = userId;
        this.userName = userName;
        this.movementType = movementType;
        this.quantity = quantity;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.notes = notes != null ? notes : "";
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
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

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Integer referenceId) {
        this.referenceId = referenceId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isInbound() {
        return TYPE_IN.equalsIgnoreCase(movementType);
    }

    public boolean isOutbound() {
        return TYPE_OUT.equalsIgnoreCase(movementType);
    }

    public boolean isAdjustment() {
        return TYPE_ADJUSTMENT.equalsIgnoreCase(movementType);
    }

    @Override
    public String toString() {
        return "StockMovement{productId=" + productId + ", type=" + movementType
                + ", qty=" + quantity + ", ref=" + referenceType + "}";
    }
}
