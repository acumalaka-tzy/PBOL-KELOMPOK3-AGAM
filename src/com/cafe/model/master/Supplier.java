package com.cafe.model.master;

import com.cafe.model.contract.Identifiable;

import java.time.LocalDateTime;

/**
 * Model pemasok barang/bahan untuk pembelian stok.
 */
public class Supplier implements Identifiable {
    private int id;
    private String name;
    private String phone;
    private String address;
    private LocalDateTime createdAt;

    public Supplier() {
        this.createdAt = LocalDateTime.now();
    }

    public Supplier(String name, String phone, String address) {
        this(0, name, phone, address, LocalDateTime.now());
    }

    public Supplier(int id, String name, String phone, String address, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
