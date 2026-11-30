package com.cafe.model.user;

import com.cafe.model.contract.Identifiable;

import java.time.LocalDateTime;

/**
 * Abstract class dasar untuk seluruh pengguna sistem (Admin dan Kasir).
 */
public abstract class User implements Identifiable {
    private int id;
    private String fullName;
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    protected User() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    protected User(String fullName, String username, String passwordHash, Role role) {
        this(0, fullName, username, passwordHash, role, true, LocalDateTime.now());
    }

    protected User(int id, String fullName, String username, String passwordHash,
                   Role role, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    /**
     * Menentukan apakah pengguna memiliki hak akses ke fitur tertentu.
     */
    public abstract boolean canAccessFeature(Feature feature);

    /**
     * Deskripsi peran pengguna pada aplikasi.
     */
    public abstract String getRoleDescription();

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isCashier() {
        return role == Role.KASIR;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    protected void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return fullName + " (" + username + " - " + (role != null ? role.getDisplayName() : "-") + ")";
    }
}
