package com.cafe.model.master;

import com.cafe.model.contract.Identifiable;

import java.util.ArrayList;
import java.util.List;

/**
 * Kelompok pilihan/varian menu untuk suatu produk (misalnya tingkat pedas, panas/dingin, topping).
 */
public class ProductOptionGroup implements Identifiable {
    public static final String SELECTION_SINGLE = "SINGLE";
    public static final String SELECTION_MULTIPLE = "MULTIPLE";

    private int id;
    private int productId;
    private String groupName;
    private String selectionType;
    private boolean required;
    private int minSelect;
    private int maxSelect;
    private List<ProductOptionValue> optionValues;

    public ProductOptionGroup() {
        this.selectionType = SELECTION_SINGLE;
        this.minSelect = 0;
        this.maxSelect = 1;
        this.optionValues = new ArrayList<>();
    }

    public ProductOptionGroup(int productId, String groupName, String selectionType,
                              boolean required, int minSelect, int maxSelect) {
        this(0, productId, groupName, selectionType, required, minSelect, maxSelect);
    }

    public ProductOptionGroup(int id, int productId, String groupName, String selectionType,
                              boolean required, int minSelect, int maxSelect) {
        this.id = id;
        this.productId = productId;
        this.groupName = groupName;
        this.selectionType = selectionType != null ? selectionType : SELECTION_SINGLE;
        this.required = required;
        this.minSelect = minSelect;
        this.maxSelect = maxSelect;
        this.optionValues = new ArrayList<>();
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

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getSelectionType() {
        return selectionType;
    }

    public void setSelectionType(String selectionType) {
        this.selectionType = selectionType;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public int getMinSelect() {
        return minSelect;
    }

    public void setMinSelect(int minSelect) {
        this.minSelect = minSelect;
    }

    public int getMaxSelect() {
        return maxSelect;
    }

    public void setMaxSelect(int maxSelect) {
        this.maxSelect = maxSelect;
    }

    public List<ProductOptionValue> getOptionValues() {
        return optionValues;
    }

    public void setOptionValues(List<ProductOptionValue> optionValues) {
        this.optionValues = optionValues != null ? optionValues : new ArrayList<>();
    }

    @Override
    public String toString() {
        return groupName != null ? groupName : "";
    }
}
