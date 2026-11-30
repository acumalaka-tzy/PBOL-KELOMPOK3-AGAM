package com.cafe.view;

import com.cafe.config.DatabaseConnection;
import com.cafe.dao.CafeSettingDao;
import com.cafe.dao.CategoryDao;
import com.cafe.dao.PaymentDao;
import com.cafe.dao.ProductDao;
import com.cafe.dao.ProductOptionDao;
import com.cafe.dao.PurchaseDao;
import com.cafe.dao.ReportDao;
import com.cafe.dao.SaleDao;
import com.cafe.dao.StockMovementDao;
import com.cafe.dao.SupplierDao;
import com.cafe.dao.UserDao;
import com.cafe.dao.jdbc.JdbcCafeSettingDao;
import com.cafe.dao.jdbc.JdbcCategoryDao;
import com.cafe.dao.jdbc.JdbcPaymentDao;
import com.cafe.dao.jdbc.JdbcProductDao;
import com.cafe.dao.jdbc.JdbcProductOptionDao;
import com.cafe.dao.jdbc.JdbcPurchaseDao;
import com.cafe.dao.jdbc.JdbcReportDao;
import com.cafe.dao.jdbc.JdbcSaleDao;
import com.cafe.dao.jdbc.JdbcStockMovementDao;
import com.cafe.dao.jdbc.JdbcSupplierDao;
import com.cafe.dao.jdbc.JdbcUserDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.CafeSetting;
import com.cafe.model.DashboardSummary;
import com.cafe.model.Feature;
import com.cafe.model.Payment;
import com.cafe.model.Product;
import com.cafe.model.Purchase;
import com.cafe.model.PurchaseDetail;
import com.cafe.model.PurchaseReportRow;
import com.cafe.model.Sale;
import com.cafe.model.SaleDetail;
import com.cafe.model.SalesReportRow;
import com.cafe.model.ServiceType;
import com.cafe.model.StockMovement;
import com.cafe.model.TopProductReportRow;
import com.cafe.model.User;
import com.cafe.service.AuthService;
import com.cafe.service.CategoryService;
import com.cafe.service.ProductService;
import com.cafe.service.SessionManager;
import com.cafe.service.SupplierService;
import com.cafe.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Penghubung terpusat antara lapisan View (GUI) dengan Service dan DAO.
 * Memastikan seluruh aturan akses dan transaksi database dijalankan konsisten.
 */
public class AppContext {
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final SupplierService supplierService;

    private final ProductDao productDao;
    private final SaleDao saleDao;
    private final PaymentDao paymentDao;
    private final PurchaseDao purchaseDao;
    private final StockMovementDao stockMovementDao;
    private final ReportDao reportDao;
    private final CafeSettingDao cafeSettingDao;

    public AppContext() {
        UserDao userDao = new JdbcUserDao();
        CategoryDao categoryDao = new JdbcCategoryDao();
        this.productDao = new JdbcProductDao();
        ProductOptionDao productOptionDao = new JdbcProductOptionDao();
        SupplierDao supplierDao = new JdbcSupplierDao();

        this.saleDao = new JdbcSaleDao();
        this.paymentDao = new JdbcPaymentDao();
        this.purchaseDao = new JdbcPurchaseDao();
        this.stockMovementDao = new JdbcStockMovementDao();
        this.reportDao = new JdbcReportDao();
        this.cafeSettingDao = new JdbcCafeSettingDao();

        SessionManager sessionManager = new SessionManager();
        this.authService = new AuthService(userDao, sessionManager);
        this.userService = new UserService(userDao, authService);
        this.categoryService = new CategoryService(categoryDao, authService);
        this.productService = new ProductService(productDao, categoryDao, productOptionDao, authService);
        this.supplierService = new SupplierService(supplierDao, authService);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public UserService getUserService() {
        return userService;
    }

    public CategoryService getCategoryService() {
        return categoryService;
    }

    public ProductService getProductService() {
        return productService;
    }

    public SupplierService getSupplierService() {
        return supplierService;
    }

    // --- Dashboard & Pengaturan Kafe ---

    public DashboardSummary getDashboardSummary(LocalDate date)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.DASHBOARD);
        return reportDao.getDashboardSummary(date != null ? date : LocalDate.now());
    }

    public CafeSetting getCafeSetting() {
        Optional<CafeSetting> setting = cafeSettingDao.getSettings();
        return setting.orElseGet(() -> new CafeSetting(
                "Warkop Agam Medan",
                "Jl. Berdikari No. 21 B, Padang Bulan, Medan",
                "0813-6142-5142",
                "Terima kasih telah berkunjung ke Warkop Agam Medan!"));
    }

    public CafeSetting saveCafeSetting(String cafeName, String address, String phone, String receiptFooter)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAdmin();
        if (cafeName == null || cafeName.isBlank()) {
            throw new ValidationException("Nama kafe wajib diisi.");
        }
        if (address == null || address.isBlank()) {
            throw new ValidationException("Alamat kafe wajib diisi.");
        }
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Nomor telepon kafe wajib diisi.");
        }
        CafeSetting current = getCafeSetting();
        current.setCafeName(cafeName.trim());
        current.setAddress(address.trim());
        current.setPhone(phone.trim());
        current.setReceiptFooter(receiptFooter != null ? receiptFooter.trim() : "");
        return cafeSettingDao.saveOrUpdate(current);
    }

    // --- Transaksi POS & Pembayaran Tunai ---

    public Sale checkoutSale(ServiceType serviceType, String tableNumber,
                             List<SaleDetail> cartItems, BigDecimal amountPaid)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException {
        authService.requireAccess(Feature.POS_SALES);
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        User currentUser = authService.requireAuthenticated();

        if (cartItems == null || cartItems.isEmpty()) {
            throw new ValidationException("Keranjang belanja tidak boleh kosong.");
        }
        if (serviceType == null) {
            throw new ValidationException("Jenis pelayanan wajib dipilih.");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleDetail item : cartItems) {
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Kuantitas item harus lebih dari 0.");
            }
            BigDecimal itemSub = item.getUnitPriceSnapshot()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            item.setSubtotal(itemSub);
            totalAmount = totalAmount.add(itemSub);
        }

        if (amountPaid == null || amountPaid.compareTo(totalAmount) < 0) {
            throw new ValidationException(
                    "Uang diterima kurang dari total tagihan (" + totalAmount.longValue() + ").");
        }
        BigDecimal changeAmount = amountPaid.subtract(totalAmount);

        BigDecimal finalTotal = totalAmount;
        return DatabaseConnection.executeInTransaction(conn -> {
            for (SaleDetail item : cartItems) {
                Product dbProduct = productDao.findById(item.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Produk '" + item.getProductNameSnapshot() + "' tidak ditemukan."));
                if (!dbProduct.isAvailable()) {
                    throw new ValidationException(
                            "Produk '" + dbProduct.getName() + "' sedang tidak tersedia.");
                }
                if (dbProduct.getStock() < item.getQuantity()) {
                    throw new ValidationException(
                            "Stok '" + dbProduct.getName() + "' tidak mencukupi (sisa "
                                    + dbProduct.getStock() + ").");
                }
            }

            String saleNumber = saleDao.generateNextSaleNumber(LocalDate.now());
            String cleanTable = serviceType == ServiceType.DINE_IN && tableNumber != null
                    ? tableNumber.trim() : null;

            Sale sale = new Sale(currentUser.getId(), saleNumber, serviceType, cleanTable,
                    finalTotal, Sale.STATUS_COMPLETED);
            sale.setCashierName(currentUser.getFullName());
            sale.setDetails(cartItems);
            Sale savedSale = saleDao.save(sale);

            Payment payment = new Payment(savedSale.getId(), amountPaid, changeAmount);
            Payment savedPayment = paymentDao.save(payment);
            savedSale.setPayment(savedPayment);

            for (SaleDetail item : cartItems) {
                productDao.adjustStock(item.getProductId(), -item.getQuantity());
                StockMovement movement = new StockMovement(
                        item.getProductId(),
                        currentUser.getId(),
                        StockMovement.TYPE_OUT,
                        item.getQuantity(),
                        StockMovement.REF_SALE,
                        savedSale.getId(),
                        "Penjualan " + saleNumber);
                stockMovementDao.save(movement);
            }
            return savedSale;
        });
    }

    public List<Sale> searchSales(LocalDate startDate, LocalDate endDate, ServiceType serviceType,
                                  Integer userId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        return saleDao.search(startDate, endDate, serviceType, userId, keyword);
    }

    public List<SaleDetail> getSaleDetails(int saleId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        return saleDao.findDetailsBySaleId(saleId);
    }

    public Optional<Payment> getPaymentBySaleId(int saleId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        return paymentDao.findBySaleId(saleId);
    }

    // --- Transaksi Pembelian & Manajemen Stok ---

    public Purchase createPurchase(int supplierId, List<PurchaseDetail> items)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        User currentUser = authService.requireAuthenticated();

        if (supplierId <= 0) {
            throw new ValidationException("Supplier wajib dipilih.");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Daftar item pembelian tidak boleh kosong.");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseDetail item : items) {
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Kuantitas pembelian harus lebih dari 0.");
            }
            if (item.getPurchasePrice() == null || item.getPurchasePrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException("Harga beli tidak boleh negatif.");
            }
            BigDecimal sub = item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            item.setSubtotal(sub);
            totalAmount = totalAmount.add(sub);
        }

        BigDecimal finalTotal = totalAmount;
        return DatabaseConnection.executeInTransaction(conn -> {
            String purchaseNumber = purchaseDao.generateNextPurchaseNumber(LocalDate.now());
            Purchase purchase = new Purchase(supplierId, currentUser.getId(), purchaseNumber, finalTotal);
            purchase.setAdminName(currentUser.getFullName());
            purchase.setDetails(items);
            Purchase saved = purchaseDao.save(purchase);

            for (PurchaseDetail item : items) {
                productDao.adjustStock(item.getProductId(), item.getQuantity());
                StockMovement movement = new StockMovement(
                        item.getProductId(),
                        currentUser.getId(),
                        StockMovement.TYPE_IN,
                        item.getQuantity(),
                        StockMovement.REF_PURCHASE,
                        saved.getId(),
                        "Pembelian " + purchaseNumber);
                stockMovementDao.save(movement);
            }
            return saved;
        });
    }

    public List<Purchase> searchPurchases(LocalDate startDate, LocalDate endDate,
                                          Integer supplierId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        return purchaseDao.search(startDate, endDate, supplierId, keyword);
    }

    public List<PurchaseDetail> getPurchaseDetails(int purchaseId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.STOCK_PURCHASE);
        return purchaseDao.findDetailsByPurchaseId(purchaseId);
    }

    public void adjustStock(int productId, int delta, String notes)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        User currentUser = authService.requireAuthenticated();

        if (delta == 0) {
            throw new ValidationException("Perubahan stok tidak boleh 0.");
        }
        if (notes == null || notes.isBlank()) {
            throw new ValidationException("Alasan penyesuaian stok wajib diisi.");
        }

        DatabaseConnection.executeInTransaction(conn -> {
            Product product = productDao.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan."));
            if (product.getStock() + delta < 0) {
                throw new ValidationException("Stok akhir tidak boleh negatif.");
            }
            productDao.adjustStock(productId, delta);
            StockMovement movement = new StockMovement(
                    productId,
                    currentUser.getId(),
                    StockMovement.TYPE_ADJUSTMENT,
                    delta,
                    StockMovement.REF_ADJUSTMENT,
                    null,
                    notes.trim());
            stockMovementDao.save(movement);
            return null;
        });
    }

    public List<StockMovement> searchStockMovements(LocalDate startDate, LocalDate endDate,
                                                    Integer productId, String movementType)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.STOCK_ADJUSTMENT);
        return stockMovementDao.search(startDate, endDate, productId, movementType);
    }

    // --- Laporan ---

    public List<SalesReportRow> getDailySalesReport(LocalDate startDate, LocalDate endDate, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getDailySalesReport(startDate, endDate, categoryId);
    }

    public List<SalesReportRow> getMonthlySalesReport(int year, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getMonthlySalesReport(year, categoryId);
    }

    public List<TopProductReportRow> getTopSellingProducts(LocalDate startDate, LocalDate endDate,
                                                           Integer categoryId, int limit)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getTopSellingProducts(startDate, endDate, categoryId, limit);
    }

    public List<PurchaseReportRow> getPurchaseReport(LocalDate startDate, LocalDate endDate, Integer supplierId)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getPurchaseReport(startDate, endDate, supplierId);
    }

    public List<Product> getLowStockReport()
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.REPORT_EXPORT);
        return reportDao.getLowStockReport();
    }
}
