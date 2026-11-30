package com.cafe.view;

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
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.master.CafeSetting;
import com.cafe.model.report.DashboardSummary;
import com.cafe.model.transaction.Payment;
import com.cafe.model.master.Product;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.transaction.Receipt;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.transaction.ServiceType;
import com.cafe.model.transaction.StockMovement;
import com.cafe.model.report.TopProductReportRow;
import com.cafe.service.auth.AuthService;
import com.cafe.service.master.CategoryService;
import com.cafe.service.transaction.PaymentService;
import com.cafe.service.master.ProductService;
import com.cafe.service.transaction.PurchaseService;
import com.cafe.service.report.ReportService;
import com.cafe.service.transaction.SalesService;
import com.cafe.service.auth.SessionManager;
import com.cafe.service.transaction.StockService;
import com.cafe.service.master.SupplierService;
import com.cafe.service.auth.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Penghubung terpusat antara lapisan View (GUI) dengan seluruh lapisan Service.
 * Memastikan alur arsitektur View -> Service -> DAO -> PostgreSQL berjalan konsisten.
 */
public class AppContext {
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final SupplierService supplierService;

    private final PaymentService paymentService;
    private final StockService stockService;
    private final SalesService salesService;
    private final PurchaseService purchaseService;
    private final ReportService reportService;

    public AppContext() {
        UserDao userDao = new JdbcUserDao();
        CategoryDao categoryDao = new JdbcCategoryDao();
        ProductDao productDao = new JdbcProductDao();
        ProductOptionDao productOptionDao = new JdbcProductOptionDao();
        SupplierDao supplierDao = new JdbcSupplierDao();

        SaleDao saleDao = new JdbcSaleDao();
        PaymentDao paymentDao = new JdbcPaymentDao();
        PurchaseDao purchaseDao = new JdbcPurchaseDao();
        StockMovementDao stockMovementDao = new JdbcStockMovementDao();
        ReportDao reportDao = new JdbcReportDao(productDao, saleDao);
        CafeSettingDao cafeSettingDao = new JdbcCafeSettingDao();

        SessionManager sessionManager = new SessionManager();
        this.authService = new AuthService(userDao, sessionManager);
        this.userService = new UserService(userDao, authService);
        this.categoryService = new CategoryService(categoryDao, authService);
        this.productService = new ProductService(productDao, categoryDao, productOptionDao, authService);
        this.supplierService = new SupplierService(supplierDao, authService);

        this.paymentService = new PaymentService(paymentDao, authService);
        this.stockService = new StockService(productDao, stockMovementDao, authService);
        this.salesService = new SalesService(
                saleDao, productDao, cafeSettingDao, productService, paymentService, stockService, authService);
        this.purchaseService = new PurchaseService(
                purchaseDao, supplierDao, productDao, stockService, authService);
        this.reportService = new ReportService(reportDao, authService);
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

    public PaymentService getPaymentService() {
        return paymentService;
    }

    public StockService getStockService() {
        return stockService;
    }

    public SalesService getSalesService() {
        return salesService;
    }

    public PurchaseService getPurchaseService() {
        return purchaseService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    // --- Dashboard & Pengaturan Kafe ---

    public DashboardSummary getDashboardSummary(LocalDate date)
            throws AuthenticationException, UnauthorizedAccessException {
        return reportService.getDashboardSummary(date);
    }

    public CafeSetting getCafeSetting() {
        return salesService.getCafeSetting();
    }

    // --- Transaksi POS, Pembayaran Tunai & Struk ---

    public Sale checkoutSale(ServiceType serviceType, String tableNumber,
                             List<SaleDetail> cartItems, BigDecimal amountPaid)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, InsufficientStockException, InvalidPaymentException {
        return salesService.checkout(serviceType, tableNumber, cartItems, amountPaid);
    }

    public Receipt generateReceipt(Sale sale)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return salesService.generateReceipt(sale);
    }

    public List<Sale> searchSales(LocalDate startDate, LocalDate endDate, ServiceType serviceType,
                                  Integer userId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return salesService.searchSales(startDate, endDate, serviceType, userId, keyword);
    }

    public List<SaleDetail> getSaleDetails(int saleId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return salesService.getSaleDetails(saleId);
    }

    public Optional<Payment> getPaymentBySaleId(int saleId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return paymentService.getPaymentBySaleId(saleId);
    }

    // --- Transaksi Pembelian & Manajemen Stok ---

    public Purchase createPurchase(int supplierId, List<PurchaseDetail> items)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        return purchaseService.createPurchase(supplierId, items);
    }

    public List<Purchase> searchPurchases(LocalDate startDate, LocalDate endDate,
                                          Integer supplierId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return purchaseService.searchPurchases(startDate, endDate, supplierId, keyword);
    }

    public List<PurchaseDetail> getPurchaseDetails(int purchaseId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return purchaseService.getPurchaseDetails(purchaseId);
    }

    public void adjustStock(int productId, int delta, String notes)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, InsufficientStockException {
        stockService.adjustStock(productId, delta, notes);
    }

    public List<StockMovement> searchStockMovements(LocalDate startDate, LocalDate endDate,
                                                    Integer productId, String movementType)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return stockService.searchMovements(startDate, endDate, productId, movementType);
    }

    // --- Laporan ---

    public List<SalesReportRow> getDailySalesReport(LocalDate startDate, LocalDate endDate, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return reportService.getDailySalesReport(startDate, endDate, categoryId);
    }

    public List<SalesReportRow> getMonthlySalesReport(int year, Integer categoryId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return reportService.getMonthlySalesReport(year, categoryId);
    }

    public List<TopProductReportRow> getTopSellingProducts(LocalDate startDate, LocalDate endDate,
                                                           Integer categoryId, int limit)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return reportService.getTopSellingProducts(startDate, endDate, categoryId, limit);
    }

    public List<PurchaseReportRow> getPurchaseReport(LocalDate startDate, LocalDate endDate, Integer supplierId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        return reportService.getPurchaseReport(startDate, endDate, supplierId);
    }

    public List<Product> getLowStockReport()
            throws AuthenticationException, UnauthorizedAccessException {
        return reportService.getLowStockReport();
    }
}
