package com.cafe.util;

import com.cafe.config.DatabaseConnection;
import com.cafe.exception.CafeException;
import com.cafe.exception.DataAccessException;
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.ValidationException;

/**
 * Helper eksekusi transaksi JDBC yang tetap menjaga rollback otomatis dari {@link DatabaseConnection}
 * sekaligus mengembalikan checked {@link CafeException} asli ke pemanggil service.
 */
public final class TransactionUtil {
    private TransactionUtil() {
    }

    public static <T> T execute(DatabaseConnection.TransactionAction<T> action)
            throws ValidationException, ResourceNotFoundException,
            InsufficientStockException, InvalidPaymentException {
        try {
            return DatabaseConnection.executeInTransaction(action);
        } catch (DataAccessException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof ValidationException) {
                throw (ValidationException) cause;
            }
            if (cause instanceof ResourceNotFoundException) {
                throw (ResourceNotFoundException) cause;
            }
            if (cause instanceof InsufficientStockException) {
                throw (InsufficientStockException) cause;
            }
            if (cause instanceof InvalidPaymentException) {
                throw (InvalidPaymentException) cause;
            }
            throw ex;
        }
    }

    public static void run(DatabaseConnection.VoidTransactionAction action)
            throws ValidationException, ResourceNotFoundException,
            InsufficientStockException, InvalidPaymentException {
        execute(conn -> {
            action.execute(conn);
            return null;
        });
    }
}
