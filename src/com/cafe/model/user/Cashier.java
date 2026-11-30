package com.cafe.model.user;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Model pengguna dengan hak akses operasional kasir.
 */
public class Cashier extends User {
    private static final Set<Feature> ALLOWED_FEATURES = EnumSet.of(
            Feature.DASHBOARD,
            Feature.POS_SALES,
            Feature.PAYMENT_RECEIPT,
            Feature.TRANSACTION_HISTORY
    );

    public Cashier() {
        super();
        setRole(Role.KASIR);
    }

    public Cashier(String fullName, String username, String passwordHash) {
        super(fullName, username, passwordHash, Role.KASIR);
    }

    public Cashier(int id, String fullName, String username, String passwordHash,
                   boolean active, LocalDateTime createdAt) {
        super(id, fullName, username, passwordHash, Role.KASIR, active, createdAt);
    }

    @Override
    public boolean canAccessFeature(Feature feature) {
        return feature != null && ALLOWED_FEATURES.contains(feature);
    }

    @Override
    public String getRoleDescription() {
        return "Kasir - Melayani pesanan, memproses pembayaran tunai, dan mencetak struk.";
    }
}
