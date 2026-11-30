package com.cafe.model.user;

/**
 * Role pengguna pada sistem Warkop Agam POS.
 */
public enum Role {
    ADMIN("Admin"),
    KASIR("Kasir");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Role tidak boleh kosong.");
        }
        String normalized = value.trim().toUpperCase();
        for (Role role : values()) {
            if (role.name().equals(normalized) || role.displayName.equalsIgnoreCase(value.trim())) {
                return role;
            }
        }
        throw new IllegalArgumentException("Role tidak dikenal: " + value);
    }
}
