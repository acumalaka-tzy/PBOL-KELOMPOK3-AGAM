package com.cafe.exception;

/**
 * Dilempar ketika input atau data tidak memenuhi aturan validasi.
 */
public class ValidationException extends CafeException {
    public ValidationException(String message) {
        super(message);
    }
}
