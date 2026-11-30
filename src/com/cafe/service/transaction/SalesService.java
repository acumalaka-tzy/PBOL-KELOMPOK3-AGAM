package com.cafe.service.transaction;

import com.cafe.service.auth.AuthService;
import com.cafe.service.master.ProductService;

import com.cafe.dao.CafeSettingDao;
import com.cafe.dao.ProductDao;
import com.cafe.dao.SaleDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.InsufficientStockException;
import com.cafe.exception.InvalidPaymentException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.master.CafeSetting;
import com.cafe.model.user.Feature;
import com.cafe.model.transaction.Payment;
import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.model.transaction.Receipt;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.SaleDetailOption;
import com.cafe.model.transaction.ServiceType;
import com.cafe.model.transaction.ShoppingCart;
import com.cafe.model.user.User;
import com.cafe.util.TransactionUtil;
import com.cafe.util.ValidationUtil;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Service penjualan POS, pengelolaan keranjang belanja, snapshot pilihan/varian menu,
 * checkout transaksional (commit/rollback), riwayat transaksi, dan pembuatan struk.
 */
public class SalesService {
    private static final String DEFAULT_CAFE_NAME = "Warkop Agam Medan";
    private static final String DEFAULT_CAFE_ADDRESS = "Jl. Berdikari No. 21 B, Padang Bulan, Medan";
    private static final String DEFAULT_CAFE_PHONE = "0813-6142-5142";
    private static final String DEFAULT_RECEIPT_FOOTER = "Terima kasih telah berkunjung ke Warkop Agam Medan!";

    private final SaleDao saleDao;
    private final ProductDao productDao;
    private final CafeSettingDao cafeSettingDao;
    private final ProductService productService;
    private final PaymentService paymentService;
    private final StockService stockService;
    private final AuthService authService;

    public SalesService(SaleDao saleDao, ProductDao productDao, CafeSettingDao cafeSettingDao,
                        ProductService productService, PaymentService paymentService,
                        StockService stockService, AuthService authService) {
        this.saleDao = Objects.requireNonNull(saleDao, "SaleDao tidak boleh null");
        this.productDao = Objects.requireNonNull(productDao, "ProductDao tidak boleh null");
        this.cafeSettingDao = Objects.requireNonNull(cafeSettingDao, "CafeSettingDao tidak boleh null");
        this.productService = Objects.requireNonNull(productService, "ProductService tidak boleh null");
        this.paymentService = Objects.requireNonNull(paymentService, "PaymentService tidak boleh null");
        this.stockService = Objects.requireNonNull(stockService, "StockService tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    // --- Pengelolaan Keranjang Belanja (ShoppingCart) ---

    public ShoppingCart createCart() {
        return new ShoppingCart();
    }

    public ShoppingCart createCart(ServiceType serviceType, String tableNumber) {
        return new ShoppingCart(serviceType, tableNumber);
    }

    /**
     * Menambahkan produk beserta daftar ID opsi/varian yang dipilih ke keranjang.
     * Memvalidasi ketersediaan, stok, dan aturan konfigurasi opsi produk (BR-06, BR-07, BR-18, BR-19, BR-20).
     */
    public SaleDetail addToCart(ShoppingCart cart, int productId, int quantity,
                                List<Integer> selectedOptionValueIds)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException, InsufficientStockException {
        authService.requireAccess(Feature.POS_SALES);
        if (cart == null) {
            throw new ValidationException("Keranjang belanja tidak boleh null.");
        }
        ValidationUtil.requirePositiveId(productId, "produk");
        if (quantity <= 0) {
            throw new ValidationException("Kuantitas penjualan harus lebih dari 0.");
        }

        Product product = productDao.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produk dengan ID " + productId + " tidak ditemukan."));

        validateProductForSale(product, cart.getTotalQuantityForProduct(productId) + quantity);

        List<ProductOptionValue> validOptions =
                productService.validateSelectedOptions(productId, selectedOptionValueIds);
        SaleDetail detail = buildSaleDetailSnapshot(product, quantity, validOptions);
        return cart.addItem(detail);
    }

    /**
     * Overload penambahan item ke keranjang menggunakan objek {@link Product} dan daftar {@link ProductOptionValue}.
     */
    public SaleDetail addToCart(ShoppingCart cart, Product product, int quantity,
                                List<ProductOptionValue> selectedOptions)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException, InsufficientStockException {
        if (product == null) {
            throw new ValidationException("Produk wajib dipilih.");
        }
        List<Integer> optionIds = new ArrayList<>();
        if (selectedOptions != null) {
            for (ProductOptionValue val : selectedOptions) {
                if (val != null) {
                    optionIds.add(val.getId());
                }
            }
        }
        return addToCart(cart, product.getId(), quantity, optionIds);
    }

    /**
     * Memperbarui kuantitas item pada keranjang sambil memastikan total stok produk tetap mencukupi.
     */
    public SaleDetail updateCartItemQuantity(ShoppingCart cart, int index, int newQuantity)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException, InsufficientStockException {
        authService.requireAccess(Feature.POS_SALES);
        if (cart == null || index < 0 || index >= cart.getItemCount()) {
            throw new ValidationException("Item keranjang tidak ditemukan.");
        }
        if (newQuantity <= 0) {
            return cart.removeItem(index);
        }

        SaleDetail target = cart.getItems().get(index);
        Product product = productDao.findById(target.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produk '" + target.getProductNameSnapshot() + "' tidak ditemukan."));

        int otherQty = cart.getTotalQuantityForProduct(target.getProductId()) - target.getQuantity();
        validateProductForSale(product, otherQty + newQuantity);
        return cart.updateItemQuantity(index, newQuantity);
    }

    public SaleDetail removeCartItem(ShoppingCart cart, int index)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.POS_SALES);
        if (cart == null || index < 0 || index >= cart.getItemCount()) {
            throw new ValidationException("Item keranjang tidak ditemukan.");
        }
        return cart.removeItem(index);
    }

    public void clearCart(ShoppingCart cart) {
        if (cart != null) {
            cart.clear();
        }
    }

    // --- Transaksi Penjualan & Checkout (Commit / Rollback) ---

    /**
     * Memproses checkout langsung dari objek {@link ShoppingCart} dan mengosongkan keranjang jika berhasil.
     */
    public Sale checkout(ShoppingCart cart, BigDecimal amountPaid)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException,
            InsufficientStockException, InvalidPaymentException {
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Keranjang belanja tidak boleh kosong.");
        }
        Sale savedSale = checkout(cart.getServiceType(), cart.getTableNumber(),
                cart.toSaleDetailList(), amountPaid);
        cart.clear();
        return savedSale;
    }

    /**
     * Menjalankan seluruh alur transaksi penjualan dalam satu transaksi JDBC (PRD 3.6):
     * 1. Validasi hak akses, keranjang, dan pembayaran tunai.
     * 2. Validasi ulang ketersediaan dan stok produk di database.
     * 3. Simpan header penjualan, detail item, dan snapshot opsi menu.
     * 4. Simpan pembayaran tunai (1:1) dengan kembalian otomatis.
     * 5. Kurangi stok produk dan catat stock_movements.
     * 6. Commit jika semua langkah berhasil; rollback jika ada kegagalan.
     */
    public Sale checkout(ServiceType serviceType, String tableNumber,
                         List<SaleDetail> cartItems, BigDecimal amountPaid)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException,
            InsufficientStockException, InvalidPaymentException {
        authService.requireAccess(Feature.POS_SALES);
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        User currentUser = authService.requireAuthenticated();

        if (cartItems == null || cartItems.isEmpty()) {
            throw new ValidationException("Keranjang belanja tidak boleh kosong.");
        }
        if (serviceType == null) {
            throw new ValidationException("Jenis pelayanan wajib dipilih.");
        }

        // Validasi item keranjang, agregasi kuantitas per produk, dan hitung ulang subtotal & total (BR-09)
        Map<Integer, Integer> requestedQtyByProduct = new LinkedHashMap<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleDetail item : cartItems) {
            if (item == null) {
                throw new ValidationException("Item keranjang tidak valid.");
            }
            ValidationUtil.requirePositiveId(item.getProductId(), "produk");
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Kuantitas item harus lebih dari 0.");
            }
            ValidationUtil.requireNonNegative(item.getUnitPriceSnapshot(), "Harga satuan item");

            if (item.getSelectedOptions() != null) {
                for (SaleDetailOption opt : item.getSelectedOptions()) {
                    if (opt == null || opt.getOptionNameSnapshot() == null || opt.getOptionNameSnapshot().isBlank()) {
                        throw new ValidationException("Snapshot nama opsi menu tidak valid.");
                    }
                    ValidationUtil.requireNonNegative(opt.getAdditionalPriceSnapshot(), "Biaya tambahan opsi");
                }
            }

            BigDecimal subtotal = item.recalculateSubtotal();
            totalAmount = totalAmount.add(subtotal);
            requestedQtyByProduct.merge(item.getProductId(), item.getQuantity(), Integer::sum);
        }

        // Validasi pembayaran tunai sebelum memulai transaksi database (BR-10)
        paymentService.validateCashPayment(totalAmount, amountPaid);

        final BigDecimal finalTotal = totalAmount;
        return TransactionUtil.execute(conn -> {
            // 1. Validasi ulang ketersediaan dan total stok untuk setiap produk (BR-06, BR-07)
            for (Map.Entry<Integer, Integer> entry : requestedQtyByProduct.entrySet()) {
                int productId = entry.getKey();
                int totalRequested = entry.getValue();
                Product dbProduct = productDao.findById(productId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Produk dengan ID " + productId + " tidak ditemukan."));
                validateProductForSale(dbProduct, totalRequested);
            }

            // 2. Buat nomor transaksi & simpan header + detail + snapshot opsi menu (BR-17, BR-20)
            String saleNumber = saleDao.generateNextSaleNumber(LocalDate.now());
            String cleanTable = (serviceType == ServiceType.DINE_IN
                    && tableNumber != null && !tableNumber.isBlank())
                    ? tableNumber.trim() : null;

            Sale sale = new Sale(currentUser.getId(), saleNumber, serviceType, cleanTable,
                    finalTotal, Sale.STATUS_COMPLETED);
            sale.setCashierName(currentUser.getFullName());
            sale.setDetails(cartItems);
            Sale savedSale = saleDao.save(sale);

            // 3. Simpan pembayaran tunai (BR-10, BR-11)
            Payment savedPayment = paymentService.processCashPayment(
                    savedSale.getId(), finalTotal, amountPaid);
            savedSale.setPayment(savedPayment);

            // 4. Kurangi stok produk dan catat stock_movements (BR-12, BR-14)
            for (SaleDetail item : cartItems) {
                stockService.reduceStockForSale(
                        item.getProductId(),
                        item.getQuantity(),
                        savedSale.getId(),
                        saleNumber,
                        currentUser.getId());
            }

            return savedSale;
        });
    }

    // --- Pembuatan & Penyimpanan Struk ---

    public CafeSetting getCafeSetting() {
        return cafeSettingDao.getSettings().orElseGet(() -> new CafeSetting(
                DEFAULT_CAFE_NAME,
                DEFAULT_CAFE_ADDRESS,
                DEFAULT_CAFE_PHONE,
                DEFAULT_RECEIPT_FOOTER));
    }

    public Receipt generateReceipt(Sale sale)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        if (sale == null) {
            throw new ValidationException("Data transaksi penjualan wajib disediakan untuk membuat struk.");
        }
        if ((sale.getDetails() == null || sale.getDetails().isEmpty()) && sale.getId() > 0) {
            sale.setDetails(saleDao.findDetailsBySaleId(sale.getId()));
        }
        Payment payment = sale.getPayment();
        if (payment == null && sale.getId() > 0) {
            payment = paymentService.getPaymentBySaleId(sale.getId()).orElse(null);
            sale.setPayment(payment);
        }
        return new Receipt(getCafeSetting(), sale, payment);
    }

    public Receipt generateReceipt(int saleId)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        Sale sale = getSaleById(saleId);
        return generateReceipt(sale);
    }

    public void saveReceiptToFile(Receipt receipt, Path targetFile)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, IOException {
        authService.requireAccess(Feature.PAYMENT_RECEIPT);
        if (receipt == null) {
            throw new ValidationException("Dokumen struk tidak boleh null.");
        }
        if (targetFile == null) {
            throw new ValidationException("Lokasi file tujuan wajib ditentukan.");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write(receipt.formatForPrint());
        }
    }

    // --- Riwayat & Pencarian Penjualan ---

    public Sale getSaleById(int saleId)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        ValidationUtil.requirePositiveId(saleId, "penjualan");
        return saleDao.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaksi penjualan dengan ID " + saleId + " tidak ditemukan."));
    }

    public Sale getSaleByNumber(String saleNumber)
            throws AuthenticationException, UnauthorizedAccessException,
            ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        String cleanNumber = ValidationUtil.requireNonBlank(saleNumber, "Nomor transaksi");
        return saleDao.findBySaleNumber(cleanNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaksi penjualan '" + cleanNumber + "' tidak ditemukan."));
    }

    public List<Sale> getRecentSales(int limit)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        return saleDao.findRecent(Math.max(1, limit));
    }

    public List<Sale> searchSales(LocalDate startDate, LocalDate endDate, ServiceType serviceType,
                                  Integer userId, String keyword)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Tanggal mulai tidak boleh melebihi tanggal akhir.");
        }
        return saleDao.search(startDate, endDate, serviceType, userId, keyword);
    }

    public List<SaleDetail> getSaleDetails(int saleId)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException {
        authService.requireAccess(Feature.TRANSACTION_HISTORY);
        ValidationUtil.requirePositiveId(saleId, "penjualan");
        return saleDao.findDetailsBySaleId(saleId);
    }

    // --- Helper Internal ---

    private void validateProductForSale(Product product, int requestedQuantity)
            throws ValidationException, InsufficientStockException {
        if (!product.isAvailable()) {
            throw new ValidationException("Produk '" + product.getName() + "' sedang tidak tersedia.");
        }
        if (product.getStock() <= 0 || product.getStock() < requestedQuantity) {
            throw new InsufficientStockException(
                    product.getId(), product.getName(), requestedQuantity, product.getStock());
        }
    }

    private SaleDetail buildSaleDetailSnapshot(Product product, int quantity,
                                               List<ProductOptionValue> validOptions) {
        BigDecimal unitPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
        List<SaleDetailOption> optionSnapshots = new ArrayList<>();
        if (validOptions != null) {
            for (ProductOptionValue val : validOptions) {
                BigDecimal extra = val.getAdditionalPrice() != null ? val.getAdditionalPrice() : BigDecimal.ZERO;
                unitPrice = unitPrice.add(extra);
                optionSnapshots.add(new SaleDetailOption(val.getId(), val.getOptionName(), extra));
            }
        }
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        SaleDetail detail = new SaleDetail(product.getId(), product.getName(), quantity, unitPrice, subtotal);
        detail.setSelectedOptions(optionSnapshots);
        return detail;
    }
}
