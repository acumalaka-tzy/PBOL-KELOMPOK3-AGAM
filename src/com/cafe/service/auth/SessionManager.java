package com.cafe.service.auth;

import com.cafe.exception.AuthenticationException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.model.user.Feature;
import com.cafe.model.user.User;

/**
 * Mengelola sesi pengguna yang sedang login dan pemeriksaan hak akses berbasis role.
 */
public class SessionManager {
    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clear() {
        this.currentUser = null;
    }

    public User requireAuthenticated() throws AuthenticationException {
        if (currentUser == null) {
            throw new AuthenticationException("Pengguna belum login. Silakan login terlebih dahulu.");
        }
        if (!currentUser.isActive()) {
            clear();
            throw new AuthenticationException("Akun pengguna sudah tidak aktif.");
        }
        return currentUser;
    }

    public void requireFeatureAccess(Feature feature)
            throws AuthenticationException, UnauthorizedAccessException {
        User user = requireAuthenticated();
        if (!user.canAccessFeature(feature)) {
            throw new UnauthorizedAccessException(
                    "Akses ditolak. Role " + user.getRole().getDisplayName()
                            + " tidak memiliki izin untuk fitur " + feature.name() + ".");
        }
    }
}
