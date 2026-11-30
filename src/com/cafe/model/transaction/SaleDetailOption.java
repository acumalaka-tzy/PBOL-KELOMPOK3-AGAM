package com.cafe.model.transaction;

import com.cafe.model.contract.Identifiable;

import java.math.BigDecimal;

/**
 * Snapshot opsi/varian menu yang dipilih pada satu item detail penjualan.
 */
public class SaleDetailOption implements Identifiable {
    private int id;
    private int saleDetailId;
    private Integer optionValueId;
    private String optionNameSnapshot;
    private BigDecimal additionalPriceSnapshot;

    public SaleDetailOption() {
        this.additionalPriceSnapshot = BigDecimal.ZERO;
    }

    public SaleDetailOption(Integer optionValueId, String optionNameSnapshot, BigDecimal additionalPriceSnapshot) {
        this(0, 0, optionValueId, optionNameSnapshot, additionalPriceSnapshot);
    }

    public SaleDetailOption(int id, int saleDetailId, Integer optionValueId,
                            String optionNameSnapshot, BigDecimal additionalPriceSnapshot) {
        this.id = id;
        this.saleDetailId = saleDetailId;
        this.optionValueId = optionValueId;
        this.optionNameSnapshot = optionNameSnapshot;
        this.additionalPriceSnapshot = additionalPriceSnapshot != null ? additionalPriceSnapshot : BigDecimal.ZERO;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getSaleDetailId() {
        return saleDetailId;
    }

    public void setSaleDetailId(int saleDetailId) {
        this.saleDetailId = saleDetailId;
    }

    public Integer getOptionValueId() {
        return optionValueId;
    }

    public void setOptionValueId(Integer optionValueId) {
        this.optionValueId = optionValueId;
    }

    public String getOptionNameSnapshot() {
        return optionNameSnapshot;
    }

    public void setOptionNameSnapshot(String optionNameSnapshot) {
        this.optionNameSnapshot = optionNameSnapshot;
    }

    public BigDecimal getAdditionalPriceSnapshot() {
        return additionalPriceSnapshot;
    }

    public void setAdditionalPriceSnapshot(BigDecimal additionalPriceSnapshot) {
        this.additionalPriceSnapshot = additionalPriceSnapshot;
    }
}
