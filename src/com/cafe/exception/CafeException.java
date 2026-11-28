package com.cafe.exception;

/**
 * Base exception untuk seluruh kesalahan bisnis dan sistem pada aplikasi Warkop Agam POS.
 */
public class CafeException extends Exception {
    public CafeException(String message) {
        super(message);
    }

    public CafeException(String message, Throwable cause) {
        super(message, cause);
    }
}
