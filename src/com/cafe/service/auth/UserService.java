package com.cafe.service.auth;

import com.cafe.dao.UserDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.DuplicateDataException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Admin;
import com.cafe.model.user.Cashier;
import com.cafe.model.user.Feature;
import com.cafe.model.user.Role;
import com.cafe.model.user.User;
import com.cafe.util.PasswordUtil;
import com.cafe.util.ValidationUtil;

import java.util.List;
import java.util.Objects;

/**
 * Service pengelolaan data pengguna (khusus Admin).
 */
public class UserService {
    private final UserDao userDao;
    private final AuthService authService;

    public UserService(UserDao userDao, AuthService authService) {
        this.userDao = Objects.requireNonNull(userDao, "UserDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    public List<User> getAllUsers() throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        return userDao.findAll();
    }

    public List<User> searchUsers(String keyword)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        if (keyword == null || keyword.isBlank()) {
            return userDao.findAll();
        }
        return userDao.search(keyword.trim());
    }

    public User getUserById(int id)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        ValidationUtil.requirePositiveId(id, "pengguna");
        return userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna dengan ID " + id + " tidak ditemukan."));
    }

    public User createUser(String fullName, String username, String rawPassword, Role role)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, DuplicateDataException {
        authService.requireAccess(Feature.USER_MANAGEMENT);

        String cleanName = ValidationUtil.requireNonBlank(fullName, "Nama lengkap");
        String cleanUsername = ValidationUtil.validateUsername(username);
        String validPassword = ValidationUtil.validatePassword(rawPassword);
        if (role == null) {
            throw new ValidationException("Role pengguna wajib dipilih.");
        }

        if (userDao.existsByUsername(cleanUsername)) {
            throw new DuplicateDataException("Username '" + cleanUsername + "' sudah digunakan.");
        }

        String passwordHash = PasswordUtil.hashPassword(validPassword);
        User newUser = instantiateUserByRole(cleanName, cleanUsername, passwordHash, role);
        return userDao.save(newUser);
    }

    public User updateUser(int id, String fullName, String username, Role role, boolean active)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DuplicateDataException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        ValidationUtil.requirePositiveId(id, "pengguna");

        User existing = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna dengan ID " + id + " tidak ditemukan."));

        String cleanName = ValidationUtil.requireNonBlank(fullName, "Nama lengkap");
        String cleanUsername = ValidationUtil.validateUsername(username);
        if (role == null) {
            throw new ValidationException("Role pengguna wajib dipilih.");
        }

        if (userDao.existsByUsernameAndNotId(cleanUsername, id)) {
            throw new DuplicateDataException("Username '" + cleanUsername + "' sudah digunakan oleh pengguna lain.");
        }

        preventSelfDeactivation(id, active);

        User updated = instantiateUserByRole(cleanName, cleanUsername, existing.getPasswordHash(), role);
        updated.setId(existing.getId());
        updated.setActive(active);
        updated.setCreatedAt(existing.getCreatedAt());

        userDao.update(updated);
        return updated;
    }

    public void changePassword(int id, String newRawPassword)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        ValidationUtil.requirePositiveId(id, "pengguna");
        String validPassword = ValidationUtil.validatePassword(newRawPassword);

        userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna dengan ID " + id + " tidak ditemukan."));

        String newHash = PasswordUtil.hashPassword(validPassword);
        userDao.updatePassword(id, newHash);
    }

    public void setUserActive(int id, boolean active)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.USER_MANAGEMENT);
        ValidationUtil.requirePositiveId(id, "pengguna");

        userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna dengan ID " + id + " tidak ditemukan."));

        preventSelfDeactivation(id, active);
        userDao.updateActiveStatus(id, active);
    }

    private void preventSelfDeactivation(int targetUserId, boolean active) throws ValidationException {
        User current = authService.getCurrentUser();
        if (!active && current != null && current.getId() == targetUserId) {
            throw new ValidationException("Tidak dapat menonaktifkan akun yang sedang digunakan login.");
        }
    }

    private User instantiateUserByRole(String fullName, String username, String passwordHash, Role role) {
        if (role == Role.ADMIN) {
            return new Admin(fullName, username, passwordHash);
        }
        return new Cashier(fullName, username, passwordHash);
    }
}
