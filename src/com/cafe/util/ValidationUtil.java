package com.cafe.util;

import com.cafe.exception.ValidationException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utilitas validasi input umum lintas service data master dan pengguna.
 */
public final class ValidationUtil {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s]{8,20}$");

    private ValidationUtil() {
    }

    public static String requireNonBlank(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " wajib diisi.");
        }
        return value.trim();
    }

    public static void requirePositiveId(int id, String entityName) throws ValidationException {
        if (id <= 0) {
            throw new ValidationException("ID " + entityName + " tidak valid.");
        }
    }

    public static void requireNonNegative(int value, String fieldName) throws ValidationException {
        if (value < 0) {
            throw new ValidationException(fieldName + " tidak boleh negatif.");
        }
    }

    public static void requireNonNegative(BigDecimal value, String fieldName) throws ValidationException {
        if (value == null) {
            throw new ValidationException(fieldName + " wajib diisi.");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException(fieldName + " tidak boleh negatif.");
        }
    }

    public static String validateUsername(String username) throws ValidationException {
        String trimmed = requireNonBlank(username, "Username");
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Username harus 3-50 karakter (huruf, angka, titik, garis bawah, atau hubung).");
        }
        return trimmed;
    }

    public static String validatePassword(String password) throws ValidationException {
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password wajib diisi.");
        }
        if (password.length() < 6) {
            throw new ValidationException("Password minimal 6 karakter.");
        }
        return password;
    }

    public static String validatePhone(String phone, String fieldName) throws ValidationException {
        String trimmed = requireNonBlank(phone, fieldName);
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException(fieldName + " harus berupa 8-20 digit angka/tanda telepon yang valid.");
        }
        return trimmed;
    }
}
