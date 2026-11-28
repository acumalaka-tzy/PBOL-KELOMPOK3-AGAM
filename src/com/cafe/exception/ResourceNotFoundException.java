package com.cafe.exception;

/**
 * Dilempar ketika data yang dicari tidak ditemukan.
 */
public class ResourceNotFoundException extends CafeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
