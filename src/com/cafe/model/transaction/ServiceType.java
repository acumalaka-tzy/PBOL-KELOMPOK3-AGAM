package com.cafe.model.transaction;

/**
 * Jenis pelayanan pesanan POS pada Warkop Agam Medan.
 */
public enum ServiceType {
    DINE_IN("Dine-in"),
    TAKEAWAY("Takeaway");

    private final String displayName;

    ServiceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ServiceType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Jenis pelayanan tidak boleh kosong.");
        }
        String normalized = value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        for (ServiceType type : values()) {
            if (type.name().equals(normalized) || type.displayName.equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Jenis pelayanan tidak dikenal: " + value);
    }
}
