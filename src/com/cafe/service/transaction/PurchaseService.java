package com.cafe.service.transaction;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.ProductDao;
import com.cafe.dao.PurchaseDao;
import com.cafe.dao.SupplierDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Feature;
import com.cafe.model.master.Product;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;
import com.cafe.model.master.Supplier;
import com.cafe.model.user.User;
import com.cafe.util.TransactionUtil;
import com.cafe.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Service transaksi pembelian stok dari supplier (khusus Admin).
 * Menjamin konsistensi header pembelian, detail item, penambahan stok, dan riwayat
 * {@code stock_movements} dalam satu transaksi JDBC (BR-05, BR-13, BR-14, BR-15, BR-17).
 */
public class PurchaseService {
    private final PurchaseDao purchaseDao;
    private final SupplierDao supplierDao;
    private final ProductDao productDao;
    private final StockService stockService;
    private final AuthService authService;

    public PurchaseService(PurchaseDao purchaseDao, SupplierDao supplierDao, ProductDao productDao,
                           StockService stockService, AuthService authService) {
        this.purchaseDao = Objects.requireNonNull(purchaseDao, "PurchaseDao tidak boleh null");
        this.supplierDao = Objects.requireNonNull(supplierDao, "SupplierDao tidak boleh null");
        this.productDao = Objects.requireNonNull(productDao, "ProductDao tidak boleh null");
        this.stockService = Objects.requireNonNull(stockService, "StockService tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    /**
     * Membuat transaksi pembelian stok baru dalam satu transaksi JDBC (PRD 3.6):
     * 1. Validasi role Admin, supplier, dan seluruh detail item.
     * 2. Hitung subtotal setiap item dan total pembelian.
     * 3. Simpan header dan detail pembelian.
     * 4. Tambah stok produk dan catat stock_movements (IN / PURCHASE).
     * 5. Commit jika semua langkah berhasil; rollback jika ada kegagalan.
     */
    public Purchase createPurchase(int supplierId, List<PurchaseDetail> items)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        User currentUser = authService.requireAuthenticated();

        ValidationUtil.requirePositiveId(supplierId, "supplier");
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Daftar item pembelian tidak boleh kosong.");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseDetail item : items) {
            if (item == null) {
                throw new ValidationException("Detail item pembelian tidak valid.");
            }
            ValidationUtil.requirePositiveId(item.getProductId(), "produk");
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Kuantitas pembelian harus lebih dari 0.");
            }
            ValidationUtil.requireNonNegative(item.getPurchasePrice(), "Harga beli");
            BigDecimal sub = item.recalculateSubtotal();
            totalAmount = totalAmount.add(sub);
        }

        final BigDecimal finalTotal = totalAmount;
        try {
            return TransactionUtil.execute(conn -> {
                Supplier supplier = supplierDao.findById(supplierId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Supplier dengan ID " + supplierId + " tidak ditemukan."));

                for (PurchaseDetail item : items) {
                    Product product = productDao.findById(item.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Produk dengan ID " + item.getProductId() + " tidak ditemukan."));
                    item.setProductName(product.getName());
                }

                String purchaseNumber = purchaseDao.generateNextPurchaseNumber(LocalDate.now());
                Purchase purchase = new Purchase(supplierId, currentUser.getId(), purchaseNumber, finalTotal);
                purchase.setSupplierName(supplier.getName());
                purchase.setAdminName(currentUser.getFullName());
                purchase.setDetails(items);
                Purchase savedPurchase = purchaseDao.save(purchase);

                for (PurchaseDetail item : items) {
                    stockService.increaseStockForPurchase(
                            item.getProductId(),
                            item.getQuantity(),
                            savedPurchase.getId(),
                            purchaseNumber,
                            currentUser.getId());
                }
                return savedPurchase;
            });
        } catch (InsufficientStockException | InvalidPaymentException impossible) {
            throw new ValidationException(impossible.getMessage());
        }
    }

    public Purchase getPurchaseById(int purchaseId)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        ValidationUtil.requirePositiveId(purchaseId, "pembelian");
        return purchaseDao.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaksi pembelian dengan ID " + purchaseId + " tidak ditemukan."));
    }

    public List<Purchase> getAllPurchases()
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        return purchaseDao.findAll();
    }

    public List<Purchase> searchPurchases(LocalDate startDate, LocalDate endDate,
                                          Integer supplierId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Tanggal mulai tidak boleh melebihi tanggal akhir.");
        }
        return purchaseDao.search(startDate, endDate, supplierId, keyword);
    }

    public List<PurchaseDetail> getPurchaseDetails(int purchaseId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        ValidationUtil.requirePositiveId(purchaseId, "pembelian");
        return purchaseDao.findDetailsByPurchaseId(purchaseId);
    }
}
