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
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.DataAccessException;
import com.cafe.exception.DataIntegrityException;
import com.cafe.model.master.CafeSetting;
import com.cafe.model.master.Category;
import com.cafe.model.report.DashboardSummary;
import com.cafe.model.transaction.Payment;
import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.user.Role;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.SaleDetailOption;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.transaction.ServiceType;
import com.cafe.model.transaction.StockMovement;
import com.cafe.model.master.Supplier;
import com.cafe.model.report.TopProductReportRow;
import com.cafe.model.user.User;
import com.cafe.service.auth.AuthService;
import com.cafe.service.master.CategoryService;
import com.cafe.service.master.ProductService;
import com.cafe.service.master.SupplierService;
import com.cafe.service.auth.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Pengujian integrasi menyeluruh antara seluruh komponen DAO, Service, dan PostgreSQL.
 */
public class DatabaseDaoIntegrationTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Mulai Uji Integrasi Database & DAO Warkop Agam POS ===");

        UserDao userDao = new JdbcUserDao();
        CategoryDao categoryDao = new JdbcCategoryDao();
        ProductDao productDao = new JdbcProductDao();
        ProductOptionDao optionDao = new JdbcProductOptionDao();
        SupplierDao supplierDao = new JdbcSupplierDao();
        CafeSettingDao settingDao = new JdbcCafeSettingDao();
        SaleDao saleDao = new JdbcSaleDao();
        PaymentDao paymentDao = new JdbcPaymentDao();
        PurchaseDao purchaseDao = new JdbcPurchaseDao();
        StockMovementDao stockDao = new JdbcStockMovementDao();
        ReportDao reportDao = new JdbcReportDao(productDao, saleDao);

        AuthService authService = new AuthService(userDao);
        UserService userService = new UserService(userDao, authService);
        CategoryService categoryService = new CategoryService(categoryDao, authService);
        ProductService productService = new ProductService(productDao, categoryDao, optionDao, authService);
        SupplierService supplierService = new SupplierService(supplierDao, authService);

        // 1. Koneksi JDBC
        DatabaseConnection.verifyConnectionOrThrow();
        assertTrue(DatabaseConnection.testConnection(), "Koneksi PostgreSQL aktif");

        // 2. Autentikasi & UserDao
        User admin = authService.login("admin", "admin123");
        assertTrue(admin.isAdmin(), "Login admin berhasil");
        assertThrows(AuthenticationException.class, () -> authService.login("nonaktif", "kasir123"),
                "Akun nonaktif ditolak saat login");
        assertThrows(AuthenticationException.class, () -> authService.login("admin", "salah123"),
                "Password salah ditolak");
        assertTrue(userService.searchUsers("kasir").size() >= 7, "Pencarian user menemukan kasir");

        User tempUser = userService.createUser("Kasir Uji", "kasir_uji_tmp", "rahasia123", Role.KASIR);
        assertTrue(tempUser.getId() > 0, "Simpan user baru mengembalikan ID");
        userService.setUserActive(tempUser.getId(), false);
        assertTrue(!userDao.findById(tempUser.getId()).orElseThrow().isActive(), "Nonaktifkan user berhasil");

        // 3. CategoryDao + CategoryService
        List<Category> categories = categoryService.getAllCategories();
        assertTrue(categories.size() == 4, "Terdapat 4 kategori awal Warkop Agam");
        assertThrows(DataIntegrityException.class, () -> categoryService.deleteCategory(1),
                "Kategori yang dipakai produk tidak boleh dihapus");
        Category tempCat = categoryService.createCategory("Kategori Uji Sementara", "Deskripsi uji");
        categoryService.updateCategory(tempCat.getId(), "Kategori Uji Update", "Deskripsi baru");
        assertTrue(categoryService.searchCategories("Kategori Uji").size() == 1, "Pencarian kategori berhasil");

        // 4. ProductDao + ProductOptionDao + ProductService
        List<Product> allProducts = productService.getAllProducts();
        assertTrue(allProducts.size() == 61, "Terdapat 61 produk awal sesuai katalog");
        assertTrue(!productService.searchProducts("Kopi", 1, true).isEmpty(), "Filter produk kopi berhasil");
        assertTrue(productService.getLowStockProducts().size() >= 3, "Deteksi produk stok menipis berhasil");
        assertThrows(DataIntegrityException.class, () -> productService.deleteProduct(1),
                "Produk yang direferensikan transaksi tidak boleh dihapus");

        Product tempProd = productService.createProduct(tempCat.getId(), "Menu Uji", "Uji deskripsi",
                new BigDecimal("15000"), 10, 2, true);
        ProductOptionGroup tempGroup = productService.addOptionGroup(tempProd.getId(), "Level Uji", "SINGLE", true, 1, 1);
        ProductOptionValue tempVal = productService.addOptionValue(tempGroup.getId(), "Pedas Uji", new BigDecimal("2000"), true);
        List<ProductOptionValue> validated = productService.validateSelectedOptions(tempProd.getId(), List.of(tempVal.getId()));
        assertTrue(validated.size() == 1, "Validasi pilihan opsi produk berhasil");
        assertTrue(tempProd.calculatePriceWithOptions(validated).compareTo(new BigDecimal("17000")) == 0,
                "Perhitungan harga dasar + biaya tambahan opsi tepat");
        assertTrue(!productDao.adjustStock(tempProd.getId(), -20), "Pengurangan stok melebihi stok ditolak");

        // 5. SupplierDao + SupplierService
        assertTrue(supplierService.getAllSuppliers().size() >= 10, "Minimal 10 supplier tersedia");
        assertThrows(DataIntegrityException.class, () -> supplierService.deleteSupplier(1),
                "Supplier dengan riwayat pembelian tidak boleh dihapus");
        Supplier tempSup = supplierService.createSupplier("Supplier Uji", "081234567890", "Jl. Uji No. 1");
        assertTrue(supplierService.searchSuppliers("Supplier Uji").size() == 1, "Pencarian supplier berhasil");

        // 6. CafeSettingDao
        CafeSetting setting = settingDao.getSettings().orElseThrow();
        assertTrue("Warkop Agam Medan".equals(setting.getCafeName()), "Pengaturan kafe terbaca");

        // 7. Transaksi JDBC (Commit & Rollback)
        int stockBefore = productDao.findById(tempProd.getId()).orElseThrow().getStock();
        String rollbackSaleNo = "TRX-TEST-ROLLBACK-001";
        boolean rolledBack = false;
        try {
            DatabaseConnection.runInTransaction(conn -> {
                Sale failSale = new Sale(admin.getId(), rollbackSaleNo, ServiceType.TAKEAWAY, null,
                        new BigDecimal("17000"), Sale.STATUS_COMPLETED);
                saleDao.save(failSale);
                productDao.adjustStock(tempProd.getId(), -2);
                throw new IllegalStateException("Simulasi kegagalan pembayaran");
            });
        } catch (IllegalStateException expected) {
            rolledBack = true;
        }
        assertTrue(rolledBack, "Exception memicu rollback transaksi");
        assertTrue(saleDao.findBySaleNumber(rollbackSaleNo).isEmpty(), "Sale batal tersimpan setelah rollback");
        assertTrue(productDao.findById(tempProd.getId()).orElseThrow().getStock() == stockBefore,
                "Stok produk tidak berubah saat transaksi rollback (BR-15)");

        // Commit transaksi penjualan lengkap
        String commitSaleNo = saleDao.generateNextSaleNumber(LocalDate.now()) + "-UJI";
        Sale savedSale = DatabaseConnection.executeInTransaction(conn -> {
            Sale s = new Sale(admin.getId(), commitSaleNo, ServiceType.DINE_IN, "Meja Uji",
                    new BigDecimal("34000"), Sale.STATUS_COMPLETED);
            SaleDetail d = new SaleDetail(tempProd.getId(), tempProd.getName(), 2,
                    new BigDecimal("17000"), new BigDecimal("34000"));
            d.getSelectedOptions().add(new SaleDetailOption(tempVal.getId(), tempVal.getOptionName(), tempVal.getAdditionalPrice()));
            s.getDetails().add(d);
            saleDao.save(s);

            Payment pay = new Payment(s.getId(), new BigDecimal("50000"), new BigDecimal("16000"));
            paymentDao.save(pay);

            assertTrue(productDao.adjustStock(tempProd.getId(), -2), "Stok berkurang setelah penjualan");
            stockDao.save(new StockMovement(tempProd.getId(), admin.getId(), StockMovement.TYPE_OUT, 2,
                    StockMovement.REF_SALE, s.getId(), "Uji penjualan " + commitSaleNo));
            return s;
        });

        Sale loadedSale = saleDao.findById(savedSale.getId()).orElseThrow();
        assertTrue(loadedSale.getDetails().size() == 1, "Detail penjualan tersimpan");
        assertTrue(loadedSale.getDetails().get(0).getSelectedOptions().size() == 1, "Snapshot opsi tersimpan");
        assertTrue(loadedSale.getPayment() != null
                && loadedSale.getPayment().getChangeAmount().compareTo(new BigDecimal("16000")) == 0,
                "Pembayaran tunai dan kembalian tersimpan");
        assertTrue(productDao.findById(tempProd.getId()).orElseThrow().getStock() == stockBefore - 2,
                "Stok produk berkurang konsisten setelah commit");

        // Commit transaksi pembelian stok
        String commitPurNo = purchaseDao.generateNextPurchaseNumber(LocalDate.now()) + "-UJI";
        Purchase savedPur = DatabaseConnection.executeInTransaction(conn -> {
            Purchase p = new Purchase(tempSup.getId(), admin.getId(), commitPurNo, new BigDecimal("50000"));
            p.getDetails().add(new PurchaseDetail(tempProd.getId(), 5, new BigDecimal("10000"), new BigDecimal("50000")));
            purchaseDao.save(p);
            productDao.adjustStock(tempProd.getId(), 5);
            stockDao.save(new StockMovement(tempProd.getId(), admin.getId(), StockMovement.TYPE_IN, 5,
                    StockMovement.REF_PURCHASE, p.getId(), "Uji pembelian " + commitPurNo));
            return p;
        });
        assertTrue(purchaseDao.findById(savedPur.getId()).orElseThrow().getDetails().size() == 1,
                "Detail pembelian tersimpan");
        assertTrue(productDao.findById(tempProd.getId()).orElseThrow().getStock() == stockBefore + 3,
                "Stok bertambah setelah pembelian");
        assertTrue(stockDao.findByProductId(tempProd.getId()).size() == 2, "Riwayat stock_movements tercatat");

        // 8. Query Pencarian, Filter, dan Laporan
        assertTrue(!saleDao.search(LocalDate.now().minusDays(2), LocalDate.now(), ServiceType.DINE_IN, null, null).isEmpty(),
                "Filter penjualan berdasarkan tanggal & jenis layanan berhasil");
        assertTrue(!purchaseDao.search(LocalDate.now().minusDays(3), LocalDate.now(), null, null).isEmpty(),
                "Filter pembelian berhasil");
        DashboardSummary dashboard = reportDao.getDashboardSummary(LocalDate.now());
        assertTrue(dashboard.getTotalProducts() >= 61, "Dashboard total produk valid");
        assertTrue(dashboard.getTodayRevenue().compareTo(BigDecimal.ZERO) > 0, "Dashboard omzet hari ini valid");

        List<SalesReportRow> dailyReport = reportDao.getDailySalesReport(LocalDate.now().minusDays(7), LocalDate.now(), null);
        assertTrue(!dailyReport.isEmpty(), "Laporan penjualan harian tersedia");
        List<SalesReportRow> monthlyReport = reportDao.getMonthlySalesReport(LocalDate.now().getYear(), 1);
        assertTrue(!monthlyReport.isEmpty(), "Laporan penjualan bulanan terfilter kategori tersedia");
        List<TopProductReportRow> topProducts = reportDao.getTopSellingProducts(LocalDate.now().minusDays(7), LocalDate.now(), null, 5);
        assertTrue(!topProducts.isEmpty(), "Laporan produk terlaris tersedia");
        List<PurchaseReportRow> purchaseReport = reportDao.getPurchaseReport(LocalDate.now().minusDays(7), LocalDate.now(), null);
        assertTrue(!purchaseReport.isEmpty(), "Laporan rekap pembelian tersedia");
        assertTrue(reportDao.getLowStockReport().size() >= 3, "Laporan stok menipis tersedia");

        // Verifikasi constraint FK RESTRICT menolak hapus paksa produk uji yang sudah bertransaksi
        boolean fkRejected = false;
        try {
            productDao.deleteById(tempProd.getId());
        } catch (DataAccessException expected) {
            fkRejected = true;
        }
        assertTrue(fkRejected, "ON DELETE RESTRICT pada PostgreSQL menolak penghapusan produk bertransaksi");

        // 9. Bersihkan data uji agar database kembali bersih sesuai seed awal
        cleanupTestData(savedSale.getId(), savedPur.getId(), tempProd.getId(), tempCat.getId(), tempSup.getId(), tempUser.getId());

        System.out.println("=== SEMUA " + passed + " UJI INTEGRASI DAO & POSTGRESQL BERHASIL ===");
    }

    private static void cleanupTestData(int saleId, int purchaseId, int productId,
                                        int categoryId, int supplierId, int userId) throws Exception {
        DatabaseConnection.runInTransaction(conn -> {
            try (var st = conn.createStatement()) {
                st.executeUpdate("DELETE FROM stock_movements WHERE product_id = " + productId);
                st.executeUpdate("DELETE FROM sale_detail_options WHERE sale_detail_id IN (SELECT id FROM sale_details WHERE sale_id = " + saleId + ")");
                st.executeUpdate("DELETE FROM payments WHERE sale_id = " + saleId);
                st.executeUpdate("DELETE FROM sale_details WHERE sale_id = " + saleId);
                st.executeUpdate("DELETE FROM sales WHERE id = " + saleId);
                st.executeUpdate("DELETE FROM purchase_details WHERE purchase_id = " + purchaseId);
                st.executeUpdate("DELETE FROM purchases WHERE id = " + purchaseId);
                st.executeUpdate("DELETE FROM products WHERE id = " + productId);
                st.executeUpdate("DELETE FROM categories WHERE id = " + categoryId);
                st.executeUpdate("DELETE FROM suppliers WHERE id = " + supplierId);
                st.executeUpdate("DELETE FROM users WHERE id = " + userId);
            }
        });
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("GAGAL: " + label);
        }
        passed++;
        System.out.println("[OK] " + label);
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, ThrowingRunnable action, String label) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                passed++;
                System.out.println("[OK] " + label);
                return;
            }
            throw new AssertionError("GAGAL (" + label + "): tipe exception " + t.getClass().getName(), t);
        }
        throw new AssertionError("GAGAL (" + label + "): seharusnya melempar " + expectedType.getSimpleName());
    }
}
