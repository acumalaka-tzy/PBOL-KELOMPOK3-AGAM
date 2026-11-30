package com.cafe.model.user;

import java.time.LocalDateTime;

/**
 * Model pengguna dengan hak akses penuh sebagai Admin.
 */
public class Admin extends User {
    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String fullName, String username, String passwordHash) {
        super(fullName, username, passwordHash, Role.ADMIN);
    }

    public Admin(int id, String fullName, String username, String passwordHash,
                 boolean active, LocalDateTime createdAt) {
        super(id, fullName, username, passwordHash, Role.ADMIN, active, createdAt);
    }

    @Override
    public boolean canAccessFeature(Feature feature) {
        return feature != null
                && feature != Feature.POS_SALES
                && feature != Feature.PAYMENT_RECEIPT;
    }

    @Override
    public String getRoleDescription() {
        return "Admin - Mengelola data master, stok, pembelian, pengguna, dan laporan.";
    }
}
