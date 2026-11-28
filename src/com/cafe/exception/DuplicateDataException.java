package com.cafe.exception;

/**
 * Dilempar ketika terjadi duplikasi data unik (misalnya username atau nama kategori).
 */
public class DuplicateDataException extends CafeException {
    public DuplicateDataException(String message) {
        super(message);
    }
}
