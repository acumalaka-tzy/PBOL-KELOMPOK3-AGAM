package com.cafe.exception;

/**
 * Dilempar ketika penghapusan atau perubahan data melanggar integritas relasi transaksi.
 */
public class DataIntegrityException extends CafeException {
    public DataIntegrityException(String message) {
        super(message);
    }
}
