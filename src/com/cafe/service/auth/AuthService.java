package com.cafe.service.auth;

import com.cafe.dao.UserDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Feature;
import com.cafe.model.user.User;
import com.cafe.util.PasswordUtil;
import com.cafe.util.ValidationUtil;

import java.util.Objects;

/**
 * Service autentikasi untuk login, logout, dan validasi hak akses Admin dan Kasir.
 */
public class AuthService {
    private final UserDao userDao;
    private final SessionManager sessionManager;

    public AuthService(UserDao userDao) {
        this(userDao, new SessionManager());
    }

    public AuthService(UserDao userDao, SessionManager sessionManager) {
        this.userDao = Objects.requireNonNull(userDao, "UserDao tidak boleh null");
        this.sessionManager = Objects.requireNonNull(sessionManager, "SessionManager tidak boleh null");
    }

    public User login(String username, String password)
            throws ValidationException, AuthenticationException {
        String cleanUsername = ValidationUtil.requireNonBlank(username, "Username");
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password wajib diisi.");
        }

        User user = userDao.findByUsername(cleanUsername)
                .orElseThrow(() -> new AuthenticationException("Username atau password salah."));

        if (!user.isActive()) {
            throw new AuthenticationException("Akun nonaktif. Hubungi Admin untuk mengaktifkan kembali.");
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new AuthenticationException("Username atau password salah.");
        }

        sessionManager.setCurrentUser(user);
        return user;
    }

    public void logout() {
        sessionManager.clear();
    }

    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public boolean hasAccess(Feature feature) {
        User user = sessionManager.getCurrentUser();
        return user != null && user.isActive() && user.canAccessFeature(feature);
    }

    public User requireAuthenticated() throws AuthenticationException {
        return sessionManager.requireAuthenticated();
    }

    public void requireAccess(Feature feature)
            throws AuthenticationException, UnauthorizedAccessException {
        sessionManager.requireFeatureAccess(feature);
    }

    public void requireAdmin()
            throws AuthenticationException, UnauthorizedAccessException {
        User user = sessionManager.requireAuthenticated();
        if (!user.isAdmin()) {
            throw new UnauthorizedAccessException("Fitur ini hanya dapat diakses oleh Admin.");
        }
    }
}
