package com.cafe.model.master;

import com.cafe.model.contract.Identifiable;

/**
 * Model informasi identitas kafe dan footer struk transaksi.
 */
public class CafeSetting implements Identifiable {
    private int id;
    private String cafeName;
    private String address;
    private String phone;
    private String receiptFooter;

    public CafeSetting() {
        this.receiptFooter = "";
    }

    public CafeSetting(String cafeName, String address, String phone, String receiptFooter) {
        this(0, cafeName, address, phone, receiptFooter);
    }

    public CafeSetting(int id, String cafeName, String address, String phone, String receiptFooter) {
        this.id = id;
        this.cafeName = cafeName;
        this.address = address;
        this.phone = phone;
        this.receiptFooter = receiptFooter != null ? receiptFooter : "";
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getCafeName() {
        return cafeName;
    }

    public void setCafeName(String cafeName) {
        this.cafeName = cafeName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getReceiptFooter() {
        return receiptFooter;
    }

    public void setReceiptFooter(String receiptFooter) {
        this.receiptFooter = receiptFooter;
    }
}
