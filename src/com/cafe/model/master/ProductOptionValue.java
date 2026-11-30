package com.cafe.model.master;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;

/**
 * Nilai pilihan pada kelompok varian menu beserta biaya tambahannya.
 */
public class ProductOptionValue implements Identifiable {
    private int id;
    private int groupId;
    private String optionName;
    private BigDecimal additionalPrice;
    private boolean active;

    public ProductOptionValue() {
        this.additionalPrice = BigDecimal.ZERO;
        this.active = true;
    }

    public ProductOptionValue(int groupId, String optionName, BigDecimal additionalPrice, boolean active) {
        this(0, groupId, optionName, additionalPrice, active);
    }

    public ProductOptionValue(int id, int groupId, String optionName,
                              BigDecimal additionalPrice, boolean active) {
        this.id = id;
        this.groupId = groupId;
        this.optionName = optionName;
        this.additionalPrice = additionalPrice != null ? additionalPrice : BigDecimal.ZERO;
        this.active = active;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getOptionName() {
        return optionName;
    }

    public void setOptionName(String optionName) {
        this.optionName = optionName;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return optionName != null ? optionName : "";
    }
}
