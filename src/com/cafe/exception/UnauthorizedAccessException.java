package com.cafe.exception;

/**
 * Dilempar ketika pengguna mencoba mengakses fitur di luar hak akses rolenya.
 */
public class UnauthorizedAccessException extends CafeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
