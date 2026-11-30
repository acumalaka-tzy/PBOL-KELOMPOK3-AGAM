package com.cafe.service.transaction;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.ProductDao;
import com.cafe.dao.StockMovementDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Feature;
import com.cafe.model.master.Product;
import com.cafe.model.transaction.StockMovement;
import com.cafe.model.user.User;
import com.cafe.util.TransactionUtil;
import com.cafe.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Service manajemen stok dan pencatatan riwayat pergerakan stok ({@code stock_movements}).
 * Menjamin stok tidak pernah negatif dan setiap perubahan stok tercatat secara konsisten
 * menggunakan transaksi database (BR-05, BR-12, BR-13, BR-14, BR-15).
 */
public class StockService {
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;
    private final AuthService authService;

    public StockService(ProductDao productDao, StockMovementDao stockMovementDao, AuthService authService) {
        this.productDao = Objects.requireNonNull(productDao, "ProductDao tidak boleh null");
        this.stockMovementDao = Objects.requireNonNull(stockMovementDao, "StockMovementDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    /**
     * Menyesuaikan stok produk secara manual oleh Admin beserta alasan penyesuaian.
     * Perubahan stok dan catatan {@link StockMovement} dieksekusi dalam satu transaksi JDBC.
     */
    public StockMovement adjustStock(int productId, int delta, String notes)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException, InsufficientStockException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        User currentUser = authService.requireAuthenticated();

        ValidationUtil.requirePositiveId(productId, "produk");
        if (delta == 0) {
            throw new ValidationException("Perubahan stok tidak boleh bernilai 0.");
        }
        String cleanNotes = ValidationUtil.requireNonBlank(notes, "Alasan penyesuaian stok");

        try {
            return TransactionUtil.execute(conn -> {
                Product product = productDao.findById(productId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Produk dengan ID " + productId + " tidak ditemukan."));

                if (product.getStock() + delta < 0) {
                    throw new InsufficientStockException(
                            product.getId(),
                            product.getName(),
                            Math.abs(delta),
                            product.getStock(),
                            "Stok akhir '" + product.getName() + "' tidak boleh negatif (stok saat ini: "
                                    + product.getStock() + ", perubahan: " + delta + ").");
                }

                boolean updated = productDao.adjustStock(productId, delta);
                if (!updated) {
                    throw new InsufficientStockException(
                            product.getId(), product.getName(), Math.abs(delta), product.getStock());
                }

                StockMovement movement = new StockMovement(
                        productId,
                        currentUser.getId(),
                        StockMovement.TYPE_ADJUSTMENT,
                        delta,
                        StockMovement.REF_ADJUSTMENT,
                        null,
                        cleanNotes);
                movement.setProductName(product.getName());
                movement.setUserName(currentUser.getFullName());
                return stockMovementDao.save(movement);
            });
        } catch (InvalidPaymentException impossible) {
            throw new ValidationException(impossible.getMessage());
        }
    }

    /**
     * Mengurangi stok produk dan mencatat pergerakan keluar ({@code OUT}) untuk transaksi penjualan.
     * Dipanggil di dalam transaksi database {@link SalesService}.
     */
    public StockMovement reduceStockForSale(int productId, int quantity, int saleId,
                                            String saleNumber, int userId)
            throws ValidationException, ResourceNotFoundException, InsufficientStockException {
        ValidationUtil.requirePositiveId(productId, "produk");
        ValidationUtil.requirePositiveId(saleId, "penjualan");
        ValidationUtil.requirePositiveId(userId, "pengguna");
        if (quantity <= 0) {
            throw new ValidationException("Kuantitas pengurangan stok harus lebih dari 0.");
        }

        Product product = productDao.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produk dengan ID " + productId + " tidak ditemukan."));

        if (!product.isAvailable()) {
            throw new ValidationException("Produk '" + product.getName() + "' sedang tidak tersedia.");
        }
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(product.getId(), product.getName(), quantity, product.getStock());
        }

        boolean updated = productDao.adjustStock(productId, -quantity);
        if (!updated) {
            throw new InsufficientStockException(product.getId(), product.getName(), quantity, product.getStock());
        }

        StockMovement movement = new StockMovement(
                productId,
                userId,
                StockMovement.TYPE_OUT,
                quantity,
                StockMovement.REF_SALE,
                saleId,
                "Penjualan " + (saleNumber != null ? saleNumber : "#" + saleId));
        movement.setProductName(product.getName());
        return stockMovementDao.save(movement);
    }

    /**
     * Menambah stok produk dan mencatat pergerakan masuk ({@code IN}) untuk transaksi pembelian.
     * Dipanggil di dalam transaksi database {@link PurchaseService}.
     */
    public StockMovement increaseStockForPurchase(int productId, int quantity, int purchaseId,
                                                  String purchaseNumber, int userId)
            throws ValidationException, ResourceNotFoundException {
        ValidationUtil.requirePositiveId(productId, "produk");
        ValidationUtil.requirePositiveId(purchaseId, "pembelian");
        ValidationUtil.requirePositiveId(userId, "pengguna");
        if (quantity <= 0) {
            throw new ValidationException("Kuantitas penambahan stok harus lebih dari 0.");
        }

        Product product = productDao.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produk dengan ID " + productId + " tidak ditemukan."));

        boolean updated = productDao.adjustStock(productId, quantity);
        if (!updated) {
            throw new ValidationException("Gagal menambah stok untuk produk '" + product.getName() + "'.");
        }

        StockMovement movement = new StockMovement(
                productId,
                userId,
                StockMovement.TYPE_IN,
                quantity,
                StockMovement.REF_PURCHASE,
                purchaseId,
                "Pembelian " + (purchaseNumber != null ? purchaseNumber : "#" + purchaseId));
        movement.setProductName(product.getName());
        return stockMovementDao.save(movement);
    }

    public List<Product> getLowStockProducts() throws AuthenticationException {
        authService.requireAuthenticated();
        return productDao.findLowStock();
    }

    public List<StockMovement> getAllMovements()
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        return stockMovementDao.findAll();
    }

    public List<StockMovement> getMovementsByProduct(int productId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        ValidationUtil.requirePositiveId(productId, "produk");
        return stockMovementDao.findByProductId(productId);
    }

    public List<StockMovement> searchMovements(LocalDate startDate, LocalDate endDate,
                                               Integer productId, String movementType)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Tanggal mulai tidak boleh melebihi tanggal akhir.");
        }
        return stockMovementDao.search(startDate, endDate, productId, movementType);
    }
}
