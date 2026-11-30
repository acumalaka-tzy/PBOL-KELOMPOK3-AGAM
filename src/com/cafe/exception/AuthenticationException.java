package com.cafe.exception;

/**
 * Dilempar ketika proses login/autentikasi gagal atau sesi tidak valid.
 */
public class AuthenticationException extends CafeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
