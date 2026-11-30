package com.cafe;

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
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Admin;
import com.cafe.model.master.CafeSetting;
import com.cafe.model.user.Cashier;
import com.cafe.model.master.Category;
import com.cafe.model.report.DashboardSummary;
import com.cafe.model.transaction.Payment;
import com.cafe.model.contract.Printable;
import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.transaction.Receipt;
import com.cafe.model.report.ReportDocument;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.SaleDetailOption;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.transaction.ServiceType;
import com.cafe.model.transaction.ShoppingCart;
import com.cafe.model.transaction.StockMovement;
import com.cafe.model.master.Supplier;
import com.cafe.model.report.TopProductReportRow;
import com.cafe.model.user.User;
import com.cafe.service.auth.AuthService;
import com.cafe.service.transaction.PaymentService;
import com.cafe.service.master.ProductService;
import com.cafe.service.transaction.PurchaseService;
import com.cafe.service.report.ReportService;
import com.cafe.service.transaction.SalesService;
import com.cafe.service.auth.SessionManager;
import com.cafe.service.transaction.StockService;
import com.cafe.util.PasswordUtil;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pengujian menyeluruh modul Anggota 4 (Backend Developer 2):
 * Model transaksi, ShoppingCart, SalesService, PaymentService, PurchaseService,
 * StockService, ReportService, Receipt (Printable), ReportDocument (Exportable),
 * validasi, custom exception, dan transaksi JDBC (commit/rollback).
 */
public class Backend2ServiceTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Mulai Pengujian Backend Developer 2 (Warkop Agam POS) ===");

        runUnitTests();

        if (DatabaseConnection.testConnection()) {
            System.out.println("\n--- PostgreSQL terdeteksi aktif: Menjalankan Uji Integrasi Transaksi JDBC ---");
            runLiveDatabaseTransactionTests();
        } else {
            System.out.println("\n[INFO] PostgreSQL tidak aktif/terkonfigurasi lokal; uji unit & alur service selesai.");
        }

        System.out.println("\n=== SEMUA PENGUJIAN BACKEND 2 LULUS (" + passed + " assertion) ===");
    }

    private static void runUnitTests() throws Exception {
        // 1. Setup In-Memory Stub DAOs & Services
        InMemoryUserDao userDao = new InMemoryUserDao();
        InMemoryProductDao productDao = new InMemoryProductDao();
        InMemoryProductOptionDao optionDao = new InMemoryProductOptionDao();
        InMemoryCategoryDao categoryDao = new InMemoryCategoryDao();
        InMemorySupplierDao supplierDao = new InMemorySupplierDao();
        InMemoryPaymentDao paymentDao = new InMemoryPaymentDao();
        InMemoryStockMovementDao movementDao = new InMemoryStockMovementDao();
        InMemoryReportDao reportDao = new InMemoryReportDao();
        InMemoryCafeSettingDao settingDao = new InMemoryCafeSettingDao();

        SessionManager sessionManager = new SessionManager();
        AuthService authService = new AuthService(userDao, sessionManager);
        ProductService productService = new ProductService(productDao, categoryDao, optionDao, authService);
        PaymentService paymentService = new PaymentService(paymentDao, authService);
        StockService stockService = new StockService(productDao, movementDao, authService);
        SalesService salesService = new SalesService(
                new InMemorySaleDao(), productDao, settingDao, productService, paymentService, stockService, authService);
        ReportService reportService = new ReportService(reportDao, authService);

        // Login sebagai Kasir
        authService.login("kasir", "kasir123");

        // 2. Uji ShoppingCart & Opsi Menu Snapshot (BR-06, BR-07, BR-18, BR-19, BR-20)
        ShoppingCart cart = salesService.createCart(ServiceType.DINE_IN, "A03");
        SaleDetail item1 = salesService.addToCart(cart, 1, 2, List.of(101, 102));
        assertEquals(new BigDecimal("18000"), item1.getUnitPriceSnapshot(),
                "Harga satuan = harga dasar 15000 + Dingin 1000 + Topping Keju 2000");
        assertEquals(new BigDecimal("36000"), item1.getSubtotal(), "Subtotal 2x 18000 = 36000");
        assertEquals(2, item1.getSelectedOptions().size(), "Snapshot opsi menu tersimpan pada SaleDetail");

        // Tambah item yang sama -> harus digabung
        salesService.addToCart(cart, 1, 1, List.of(102, 101));
        assertEquals(1, cart.getItemCount(), "Item dengan produk dan opsi identik digabung");
        assertEquals(3, cart.getTotalQuantity(), "Total kuantitas menjadi 3");
        assertEquals(new BigDecimal("54000"), cart.getTotalAmount(), "Total keranjang = 3 x 18000 = 54000");

        // Stok tidak cukup -> InsufficientStockException
        assertThrows(InsufficientStockException.class,
                () -> salesService.addToCart(cart, 1, 50, List.of(101)),
                "Penambahan melebihi stok melempar InsufficientStockException");

        // Produk tidak tersedia -> ValidationException
        assertThrows(ValidationException.class,
                () -> salesService.addToCart(cart, 2, 1, Collections.emptyList()),
                "Produk tidak tersedia ditolak (BR-06)");

        // Update kuantitas dan hapus item
        salesService.updateCartItemQuantity(cart, 0, 2);
        assertEquals(new BigDecimal("36000"), cart.getTotalAmount(), "Update kuantitas memperbarui total keranjang");
        salesService.removeCartItem(cart, 0);
        assertTrue(cart.isEmpty(), "Hapus item mengosongkan keranjang");

        // 3. Uji PaymentService (BR-10, BR-11)
        BigDecimal changeExact = paymentService.calculateChange(new BigDecimal("36000"), new BigDecimal("36000"));
        assertEquals(BigDecimal.ZERO, changeExact, "Pembayaran uang pas menghasilkan kembalian 0");

        BigDecimal changeOver = paymentService.calculateChange(new BigDecimal("36000"), new BigDecimal("50000"));
        assertEquals(new BigDecimal("14000"), changeOver, "Pembayaran lebih menghitung kembalian otomatis");

        assertThrows(InvalidPaymentException.class,
                () -> paymentService.calculateChange(new BigDecimal("36000"), new BigDecimal("30000")),
                "Uang kurang dari tagihan melempar InvalidPaymentException (BR-10)");

        Payment savedPay = paymentService.processCashPayment(10, new BigDecimal("36000"), new BigDecimal("50000"));
        assertTrue(savedPay.isPaid(), "Status pembayaran PAID");
        assertEquals(Payment.METHOD_CASH, savedPay.getPaymentMethod(), "Metode pembayaran TUNAI");
        assertThrows(InvalidPaymentException.class,
                () -> paymentService.processCashPayment(10, new BigDecimal("36000"), new BigDecimal("50000")),
                "Pembayaran ganda untuk 1 penjualan ditolak (relasi 1:1)");

        // 4. Uji Pembatasan Role (BR-02)
        assertThrows(UnauthorizedAccessException.class,
                () -> stockService.adjustStock(1, 5, "Restock"),
                "Kasir ditolak menyesuaikan stok");
        assertThrows(UnauthorizedAccessException.class,
                () -> reportService.getDailySalesReport(LocalDate.now().minusDays(7), LocalDate.now(), null),
                "Kasir ditolak mengakses laporan penjualan");
        assertTrue(reportService.getDashboardSummary(LocalDate.now()) != null,
                "Kasir diizinkan mengakses ringkasan Dashboard");

        // 5. Uji Receipt (Printable) dan simpan file TXT
        Sale sampleSale = new Sale(2, "TRX-20261129-0001", ServiceType.DINE_IN, "A03",
                new BigDecimal("36000"), Sale.STATUS_COMPLETED);
        sampleSale.setCashierName("Kasir Demo");
        sampleSale.addDetail(item1);
        sampleSale.setPayment(savedPay);

        Receipt receipt = salesService.generateReceipt(sampleSale);
        Printable printable = receipt;
        String receiptText = printable.formatForPrint();
        assertTrue(receiptText.contains("Warkop Agam Medan"), "Struk memuat nama kafe");
        assertTrue(receiptText.contains("TRX-20261129-0001"), "Struk memuat nomor transaksi");
        assertTrue(receiptText.contains("Dingin"), "Struk memuat opsi menu yang dipilih");
        assertTrue(receiptText.contains("KEMBALIAN"), "Struk memuat kembalian");

        Path tempReceiptFile = Files.createTempFile("warkop-struk-", ".txt");
        try {
            salesService.saveReceiptToFile(receipt, tempReceiptFile);
            String savedReceipt = Files.readString(tempReceiptFile, StandardCharsets.UTF_8);
            assertTrue(savedReceipt.contains("TRX-20261129-0001"), "File struk .TXT berhasil disimpan");
        } finally {
            Files.deleteIfExists(tempReceiptFile);
        }

        // 6. Uji ReportService & Exportable (CSV/TXT) sebagai Admin
        authService.login("admin", "admin123");
        assertThrows(ValidationException.class,
                () -> reportService.getDailySalesReport(LocalDate.now(), LocalDate.now().minusDays(5), null),
                "Rentang tanggal terbalik ditolak");

        ReportDocument dailyDoc = reportService.buildDailySalesDocument(
                reportService.getDailySalesReport(LocalDate.now().minusDays(1), LocalDate.now(), null),
                LocalDate.now().minusDays(1), LocalDate.now());
        Path tempCsv = Files.createTempFile("warkop-report-", ".csv");
        Path tempTxt = Files.createTempFile("warkop-report-", ".txt");
        try {
            reportService.exportToCsv(dailyDoc, tempCsv);
            reportService.exportToTxt(dailyDoc, tempTxt);
            String csvContent = Files.readString(tempCsv, StandardCharsets.UTF_8);
            String txtContent = Files.readString(tempTxt, StandardCharsets.UTF_8);
            assertTrue(csvContent.contains("Periode,Jumlah Transaksi,Total Omzet"), "Ekspor CSV valid");
            assertTrue(txtContent.contains("LAPORAN PENJUALAN HARIAN"), "Ekspor TXT valid");
        } finally {
            Files.deleteIfExists(tempCsv);
            Files.deleteIfExists(tempTxt);
        }

        // 7. Uji Validasi PurchaseService & StockService (input invalid sebelum DB)
        PurchaseService purchaseService = new PurchaseService(
                new InMemoryPurchaseDao(), supplierDao, productDao, stockService, authService);
        assertThrows(ValidationException.class,
                () -> purchaseService.createPurchase(1, Collections.emptyList()),
                "Pembelian tanpa item ditolak");
        assertThrows(ValidationException.class,
                () -> purchaseService.createPurchase(1, List.of(new PurchaseDetail(1, 0, BigDecimal.TEN, BigDecimal.ZERO))),
                "Pembelian kuantitas 0 ditolak");
        assertThrows(ValidationException.class,
                () -> stockService.adjustStock(1, 0, "Nol"),
                "Penyesuaian stok 0 ditolak");
        assertThrows(ValidationException.class,
                () -> stockService.adjustStock(1, 5, "   "),
                "Penyesuaian stok tanpa alasan ditolak");
    }

    private static void runLiveDatabaseTransactionTests() throws Exception {
        UserDao userDao = new JdbcUserDao();
        CategoryDao categoryDao = new JdbcCategoryDao();
        ProductDao productDao = new JdbcProductDao();
        ProductOptionDao optionDao = new JdbcProductOptionDao();
        SupplierDao supplierDao = new JdbcSupplierDao();
        SaleDao saleDao = new JdbcSaleDao();
        PaymentDao paymentDao = new JdbcPaymentDao();
        PurchaseDao purchaseDao = new JdbcPurchaseDao();
        StockMovementDao movementDao = new JdbcStockMovementDao();
        ReportDao reportDao = new JdbcReportDao(productDao, saleDao);
        CafeSettingDao settingDao = new JdbcCafeSettingDao();

        AuthService authService = new AuthService(userDao);
        ProductService productService = new ProductService(productDao, categoryDao, optionDao, authService);
        PaymentService paymentService = new PaymentService(paymentDao, authService);
        StockService stockService = new StockService(productDao, movementDao, authService);
        SalesService salesService = new SalesService(
                saleDao, productDao, settingDao, productService, paymentService, stockService, authService);
        PurchaseService purchaseService = new PurchaseService(
                purchaseDao, supplierDao, productDao, stockService, authService);
        ReportService reportService = new ReportService(reportDao, authService);

        authService.login("admin", "admin123");

        Product product = productDao.findAvailable().get(0);
        Supplier supplier = supplierDao.findAll().get(0);
        int initialStock = product.getStock();

        // 1. Pembelian stok -> stok bertambah dan tercatat
        PurchaseDetail pd = new PurchaseDetail(product.getId(), 5, new BigDecimal("5000"), new BigDecimal("25000"));
        Purchase savedPurchase = purchaseService.createPurchase(supplier.getId(), List.of(pd));
        assertTrue(savedPurchase.getId() > 0, "Purchase tersimpan di PostgreSQL");
        assertEquals(initialStock + 5, productDao.findById(product.getId()).orElseThrow().getStock(),
                "Stok bertambah +5 setelah pembelian berhasil");

        // 2. Penjualan berhasil -> stok berkurang, payment tersimpan, struk terbentuk
        SaleDetail sd = new SaleDetail(product.getId(), product.getName(), 2,
                product.getPrice(), product.getPrice().multiply(BigDecimal.valueOf(2)));
        BigDecimal payAmount = sd.getSubtotal().add(new BigDecimal("10000"));
        Sale savedSale = salesService.checkout(ServiceType.TAKEAWAY, null, List.of(sd), payAmount);
        assertTrue(savedSale.getId() > 0 && savedSale.getPayment() != null, "Sale & Payment tersimpan");
        assertEquals(new BigDecimal("10000"), savedSale.getPayment().getChangeAmount(), "Kembalian tersimpan akurat");
        assertEquals(initialStock + 3, productDao.findById(product.getId()).orElseThrow().getStock(),
                "Stok berkurang -2 setelah penjualan berhasil");

        // 3. Penjualan gagal (stok tidak cukup) -> rollback, stok tidak berubah (BR-15)
        int stockBeforeFail = productDao.findById(product.getId()).orElseThrow().getStock();
        SaleDetail overQty = new SaleDetail(product.getId(), product.getName(), stockBeforeFail + 999,
                product.getPrice(), product.getPrice().multiply(BigDecimal.valueOf(stockBeforeFail + 999)));
        assertThrows(InsufficientStockException.class,
                () -> salesService.checkout(ServiceType.DINE_IN, "B1", List.of(overQty),
                        overQty.getSubtotal().add(BigDecimal.TEN)),
                "Checkout melebihi stok melempar InsufficientStockException");
        assertEquals(stockBeforeFail, productDao.findById(product.getId()).orElseThrow().getStock(),
                "Stok tidak berubah saat transaksi penjualan gagal (rollback)");

        // 4. Penyesuaian stok negatif melebihi stok -> ditolak & rollback
        assertThrows(InsufficientStockException.class,
                () -> stockService.adjustStock(product.getId(), -(stockBeforeFail + 10), "Uji negatif"),
                "Penyesuaian menyebabkan stok negatif ditolak");
        assertEquals(stockBeforeFail, productDao.findById(product.getId()).orElseThrow().getStock(),
                "Stok tetap utuh setelah penyesuaian ditolak");

        // 5. Kembalikan stok ke nilai awal dengan penyesuaian
        stockService.adjustStock(product.getId(), -3, "Penyesuaian pasca uji otomatis Backend 2");
        assertEquals(initialStock, productDao.findById(product.getId()).orElseThrow().getStock(),
                "Stok kembali ke posisi semula");

        // 6. Laporan langsung dari database
        assertTrue(reportService.getDashboardSummary(LocalDate.now()).getTodayTransactionCount() >= 1,
                "Dashboard membaca transaksi hari ini dari PostgreSQL");
    }

    // --- Assertion Helpers ---

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("GAGAL: " + label);
        }
        passed++;
        System.out.println("[OK] " + label);
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        boolean eq = (expected instanceof BigDecimal && actual instanceof BigDecimal)
                ? ((BigDecimal) expected).compareTo((BigDecimal) actual) == 0
                : java.util.Objects.equals(expected, actual);
        if (!eq) {
            throw new AssertionError("GAGAL: " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
        passed++;
        System.out.println("[OK] " + label);
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertThrows(Class<? extends Throwable> expectedType,
                                     ThrowingRunnable action, String label) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                passed++;
                System.out.println("[OK] " + label + " (" + ex.getClass().getSimpleName() + ")");
                return;
            }
            throw new AssertionError("GAGAL: " + label + " (expected " + expectedType.getSimpleName()
                    + ", got " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")", ex);
        }
        throw new AssertionError("GAGAL: " + label + " (tidak ada exception yang dilempar)");
    }

    // --- Minimal In-Memory Stub DAOs untuk Pengujian Unit Offline ---

    private static class InMemoryUserDao implements UserDao {
        private final Map<String, User> users = new LinkedHashMap<>();

        InMemoryUserDao() {
            users.put("admin", new Admin(1, "Admin Demo", "admin",
                    PasswordUtil.hashPassword("admin123"), true, LocalDateTime.now()));
            users.put("kasir", new Cashier(2, "Kasir Demo", "kasir",
                    PasswordUtil.hashPassword("kasir123"), true, LocalDateTime.now()));
        }

        @Override public Optional<User> findById(int id) {
            return users.values().stream().filter(u -> u.getId() == id).findFirst();
        }
        @Override public Optional<User> findByUsername(String username) {
            return Optional.ofNullable(users.get(username));
        }
        @Override public List<User> findAll() { return new ArrayList<>(users.values()); }
        @Override public List<User> search(String keyword) { return findAll(); }
        @Override public User save(User user) { return user; }
        @Override public void update(User user) {}
        @Override public void updatePassword(int userId, String passwordHash) {}
        @Override public void updateActiveStatus(int userId, boolean active) {}
        @Override public boolean existsByUsername(String username) { return users.containsKey(username); }
        @Override public boolean existsByUsernameAndNotId(String username, int excludeId) { return false; }
    }

    private static class InMemoryCategoryDao implements CategoryDao {
        @Override public Optional<Category> findById(int id) { return Optional.of(new Category(1, "Kopi", "", LocalDateTime.now())); }
        @Override public Optional<Category> findByName(String name) { return Optional.empty(); }
        @Override public List<Category> findAll() { return List.of(new Category(1, "Kopi", "", LocalDateTime.now())); }
        @Override public List<Category> search(String keyword) { return findAll(); }
        @Override public Category save(Category category) { return category; }
        @Override public void update(Category category) {}
        @Override public void deleteById(int id) {}
        @Override public boolean existsByName(String name) { return false; }
        @Override public boolean existsByNameAndNotId(String name, int excludeId) { return false; }
        @Override public boolean isUsedByProducts(int categoryId) { return false; }
    }

    private static class InMemoryProductDao implements ProductDao {
        private final Map<Integer, Product> map = new LinkedHashMap<>();

        InMemoryProductDao() {
            map.put(1, new Product(1, 1, "Kopi", "Kopi Sanger", "", new BigDecimal("15000"),
                    10, 3, true, LocalDateTime.now(), LocalDateTime.now()));
            map.put(2, new Product(2, 1, "Kopi", "TST Habis", "", new BigDecimal("18000"),
                    0, 3, false, LocalDateTime.now(), LocalDateTime.now()));
        }

        @Override public Optional<Product> findById(int id) { return Optional.ofNullable(map.get(id)); }
        @Override public List<Product> findAll() { return new ArrayList<>(map.values()); }
        @Override public List<Product> findByCategoryId(int categoryId) { return findAll(); }
        @Override public List<Product> findAvailable() { return List.of(map.get(1)); }
        @Override public List<Product> findLowStock() { return List.of(map.get(2)); }
        @Override public List<Product> search(String keyword, Integer categoryId, Boolean onlyAvailable) { return findAll(); }
        @Override public Product save(Product product) { return product; }
        @Override public void update(Product product) {}
        @Override public void deleteById(int id) {}
        @Override public void updateAvailability(int productId, boolean available) {}
        @Override public boolean adjustStock(int productId, int delta) {
            Product p = map.get(productId);
            if (p == null || p.getStock() + delta < 0) return false;
            p.setStock(p.getStock() + delta);
            return true;
        }
        @Override public void updateStock(int productId, int newStock) {}
        @Override public boolean existsByNameInCategory(String name, int categoryId) { return false; }
        @Override public boolean existsByNameInCategoryAndNotId(String name, int categoryId, int excludeId) { return false; }
        @Override public boolean isReferencedInTransactions(int productId) { return false; }
    }

    private static class InMemoryProductOptionDao implements ProductOptionDao {
        private final ProductOptionGroup tempGroup =
                new ProductOptionGroup(10, 1, "Suhu", ProductOptionGroup.SELECTION_SINGLE, true, 1, 1);
        private final ProductOptionGroup toppingGroup =
                new ProductOptionGroup(11, 1, "Topping", ProductOptionGroup.SELECTION_MULTIPLE, false, 0, 2);

        @Override public List<ProductOptionGroup> findGroupsByProductId(int productId) {
            return productId == 1 ? List.of(tempGroup, toppingGroup) : Collections.emptyList();
        }
        @Override public List<ProductOptionValue> findValuesByGroupId(int groupId) {
            if (groupId == 10) {
                return List.of(
                        new ProductOptionValue(100, 10, "Panas", BigDecimal.ZERO, true),
                        new ProductOptionValue(101, 10, "Dingin", new BigDecimal("1000"), true));
            }
            if (groupId == 11) {
                return List.of(
                        new ProductOptionValue(102, 11, "Topping Keju", new BigDecimal("2000"), true));
            }
            return Collections.emptyList();
        }
        @Override public Optional<ProductOptionGroup> findGroupById(int groupId) { return Optional.empty(); }
        @Override public Optional<ProductOptionValue> findValueById(int valueId) { return Optional.empty(); }
        @Override public ProductOptionGroup saveGroup(ProductOptionGroup group) { return group; }
        @Override public ProductOptionValue saveValue(ProductOptionValue value) { return value; }
        @Override public void updateGroup(ProductOptionGroup group) {}
        @Override public void updateValue(ProductOptionValue value) {}
        @Override public void deleteGroupById(int groupId) {}
        @Override public void deleteValueById(int valueId) {}
    }

    private static class InMemorySupplierDao implements SupplierDao {
        @Override public Optional<Supplier> findById(int id) {
            return id == 1 ? Optional.of(new Supplier(1, "Supplier Kopi Medan", "08123456789", "Medan", LocalDateTime.now()))
                    : Optional.empty();
        }
        @Override public List<Supplier> findAll() { return List.of(findById(1).orElseThrow()); }
        @Override public List<Supplier> search(String keyword) { return findAll(); }
        @Override public Supplier save(Supplier supplier) { return supplier; }
        @Override public void update(Supplier supplier) {}
        @Override public void deleteById(int id) {}
        @Override public boolean existsByName(String name) { return false; }
        @Override public boolean existsByNameAndNotId(String name, int excludeId) { return false; }
        @Override public boolean hasPurchases(int supplierId) { return false; }
    }

    private static class InMemoryPaymentDao implements PaymentDao {
        private final Map<Integer, Payment> bySaleId = new LinkedHashMap<>();
        private int seq = 1;

        @Override public Optional<Payment> findById(int id) {
            return bySaleId.values().stream().filter(p -> p.getId() == id).findFirst();
        }
        @Override public Optional<Payment> findBySaleId(int saleId) { return Optional.ofNullable(bySaleId.get(saleId)); }
        @Override public List<Payment> findByDateRange(LocalDate s, LocalDate e) { return new ArrayList<>(bySaleId.values()); }
        @Override public Payment save(Payment payment) {
            payment.setId(seq++);
            bySaleId.put(payment.getSaleId(), payment);
            return payment;
        }
    }

    private static class InMemorySaleDao implements SaleDao {
        @Override public Optional<Sale> findById(int id) { return Optional.empty(); }
        @Override public Optional<Sale> findBySaleNumber(String saleNumber) { return Optional.empty(); }
        @Override public List<Sale> findAll() { return Collections.emptyList(); }
        @Override public List<Sale> findRecent(int limit) { return Collections.emptyList(); }
        @Override public List<Sale> search(LocalDate s, LocalDate e, ServiceType st, Integer u, String k) { return Collections.emptyList(); }
        @Override public List<SaleDetail> findDetailsBySaleId(int saleId) { return Collections.emptyList(); }
        @Override public Sale save(Sale sale) { sale.setId(1); return sale; }
        @Override public void updateStatus(int saleId, String status) {}
        @Override public String generateNextSaleNumber(LocalDate date) { return "TRX-TEST-0001"; }
    }

    private static class InMemoryPurchaseDao implements PurchaseDao {
        @Override public Optional<Purchase> findById(int id) { return Optional.empty(); }
        @Override public Optional<Purchase> findByPurchaseNumber(String purchaseNumber) { return Optional.empty(); }
        @Override public List<Purchase> findAll() { return Collections.emptyList(); }
        @Override public List<Purchase> search(LocalDate s, LocalDate e, Integer sup, String k) { return Collections.emptyList(); }
        @Override public List<PurchaseDetail> findDetailsByPurchaseId(int purchaseId) { return Collections.emptyList(); }
        @Override public Purchase save(Purchase purchase) { purchase.setId(1); return purchase; }
        @Override public String generateNextPurchaseNumber(LocalDate date) { return "PO-TEST-0001"; }
    }

    private static class InMemoryStockMovementDao implements StockMovementDao {
        private final List<StockMovement> movements = new ArrayList<>();
        @Override public List<StockMovement> findAll() { return movements; }
        @Override public List<StockMovement> findByProductId(int productId) { return movements; }
        @Override public List<StockMovement> search(LocalDate s, LocalDate e, Integer p, String t) { return movements; }
        @Override public StockMovement save(StockMovement m) { m.setId(movements.size() + 1); movements.add(m); return m; }
    }

    private static class InMemoryReportDao implements ReportDao {
        @Override public DashboardSummary getDashboardSummary(LocalDate date) {
            return new DashboardSummary(new BigDecimal("150000"), 5, 61, 0, Collections.emptyList(), Collections.emptyList());
        }
        @Override public List<SalesReportRow> getDailySalesReport(LocalDate s, LocalDate e, Integer c) {
            return List.of(new SalesReportRow("2026-11-29", 5, new BigDecimal("150000")));
        }
        @Override public List<SalesReportRow> getMonthlySalesReport(int year, Integer c) {
            return List.of(new SalesReportRow("2026-11", 120, new BigDecimal("4200000")));
        }
        @Override public List<TopProductReportRow> getTopSellingProducts(LocalDate s, LocalDate e, Integer c, int limit) {
            return List.of(new TopProductReportRow(1, "Kopi Sanger", "Kopi", 40, new BigDecimal("600000")));
        }
        @Override public List<PurchaseReportRow> getPurchaseReport(LocalDate s, LocalDate e, Integer sup) {
            return Collections.emptyList();
        }
        @Override public List<Product> getLowStockReport() { return Collections.emptyList(); }
        @Override public BigDecimal getTotalRevenue(LocalDate s, LocalDate e, Integer c) { return new BigDecimal("150000"); }
        @Override public int getTotalTransactionCount(LocalDate s, LocalDate e) { return 5; }
    }

    private static class InMemoryCafeSettingDao implements CafeSettingDao {
        @Override public Optional<CafeSetting> getSettings() {
            return Optional.of(new CafeSetting("Warkop Agam Medan", "Jl. Berdikari No. 21 B", "0813-6142-5142", "Terima kasih!"));
        }
        @Override public CafeSetting saveOrUpdate(CafeSetting setting) { return setting; }
    }
}
