package com.cafe.exception;

/**
 * Unchecked exception untuk kesalahan akses database JDBC, query SQL, atau transaksi.
 */
public class DataAccessException extends RuntimeException {
    private final String sqlState;

    public DataAccessException(String message) {
        super(message);
        this.sqlState = null;
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
        this.sqlState = null;
    }

    public DataAccessException(String message, String sqlState, Throwable cause) {
        super(message, cause);
        this.sqlState = sqlState;
    }

    public String getSqlState() {
        return sqlState;
    }
}
