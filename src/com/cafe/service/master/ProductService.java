package com.cafe.service.master;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.CategoryDao;
import com.cafe.dao.ProductDao;
import com.cafe.dao.ProductOptionDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.DataIntegrityException;
import com.cafe.exception.DuplicateDataException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.master.Category;
import com.cafe.model.user.Feature;
import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Service CRUD produk beserta validasi harga, stok, kategori, dan pilihan/varian menu.
 */
public class ProductService {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final ProductOptionDao productOptionDao;
    private final AuthService authService;

    public ProductService(ProductDao productDao, CategoryDao categoryDao,
                          ProductOptionDao productOptionDao, AuthService authService) {
        this.productDao = Objects.requireNonNull(productDao, "ProductDao tidak boleh null");
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao tidak boleh null");
        this.productOptionDao = Objects.requireNonNull(productOptionDao, "ProductOptionDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    public List<Product> getAllProducts() throws AuthenticationException {
        authService.requireAuthenticated();
        return productDao.findAll();
    }

    public List<Product> getAvailableProducts() throws AuthenticationException {
        authService.requireAuthenticated();
        return productDao.findAvailable();
    }

    public List<Product> getLowStockProducts() throws AuthenticationException {
        authService.requireAuthenticated();
        return productDao.findLowStock();
    }

    public List<Product> searchProducts(String keyword, Integer categoryId, Boolean onlyAvailable)
            throws AuthenticationException {
        authService.requireAuthenticated();
        String cleanKeyword = keyword != null ? keyword.trim() : null;
        return productDao.search(cleanKeyword, categoryId, onlyAvailable);
    }

    public Product getProductById(int id)
            throws AuthenticationException, ValidationException, ResourceNotFoundException {
        authService.requireAuthenticated();
        ValidationUtil.requirePositiveId(id, "produk");
        Product product = productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + id + " tidak ditemukan."));
        product.setOptionGroups(getOptionGroupsForProduct(id));
        return product;
    }

    public Product createProduct(int categoryId, String name, String description, BigDecimal price,
                                 int stock, int minStock, boolean available)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_PRODUCT);

        Category category = validateCategoryExists(categoryId);
        String cleanName = ValidationUtil.requireNonBlank(name, "Nama produk");
        String cleanDesc = description != null ? description.trim() : "";
        validateProductNumbers(price, stock, minStock);

        if (productDao.existsByNameInCategory(cleanName, categoryId)) {
            throw new DuplicateDataException("Produk '" + cleanName + "' sudah ada pada kategori tersebut.");
        }

        Product product = new Product(categoryId, cleanName, cleanDesc, price, stock, minStock, available);
        product.setCategoryName(category.getName());
        return productDao.save(product);
    }

    public Product updateProduct(int id, int categoryId, String name, String description, BigDecimal price,
                                 int stock, int minStock, boolean available)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_PRODUCT);
        ValidationUtil.requirePositiveId(id, "produk");

        Product existing = productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + id + " tidak ditemukan."));

        Category category = validateCategoryExists(categoryId);
        String cleanName = ValidationUtil.requireNonBlank(name, "Nama produk");
        String cleanDesc = description != null ? description.trim() : "";
        validateProductNumbers(price, stock, minStock);

        if (productDao.existsByNameInCategoryAndNotId(cleanName, categoryId, id)) {
            throw new DuplicateDataException("Produk '" + cleanName + "' sudah digunakan pada kategori tersebut.");
        }

        existing.setCategoryId(categoryId);
        existing.setCategoryName(category.getName());
        existing.setName(cleanName);
        existing.setDescription(cleanDesc);
        existing.setPrice(price);
        existing.setStock(stock);
        existing.setMinStock(minStock);
        existing.setAvailable(available);
        existing.setUpdatedAt(LocalDateTime.now());

        productDao.update(existing);
        return existing;
    }

    public void deleteProduct(int id)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DataIntegrityException {
        authService.requireAccess(Feature.MASTER_PRODUCT);
        ValidationUtil.requirePositiveId(id, "produk");

        productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + id + " tidak ditemukan."));

        if (productDao.isReferencedInTransactions(id)) {
            throw new DataIntegrityException(
                    "Produk tidak dapat dihapus secara fisik karena sudah direferensikan oleh transaksi. "
                            + "Nonaktifkan status ketersediaan produk sebagai gantinya.");
        }

        productDao.deleteById(id);
    }

    public void setProductAvailability(int id, boolean available)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.MASTER_PRODUCT);
        ValidationUtil.requirePositiveId(id, "produk");

        productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + id + " tidak ditemukan."));

        productDao.updateAvailability(id, available);
    }

    // --- Pengelolaan dan validasi pilihan/varian menu (BR-18 & BR-19) ---

    public List<ProductOptionGroup> getOptionGroupsForProduct(int productId)
            throws AuthenticationException, ValidationException, ResourceNotFoundException {
        authService.requireAuthenticated();
        ValidationUtil.requirePositiveId(productId, "produk");

        productDao.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + productId + " tidak ditemukan."));

        List<ProductOptionGroup> groups = productOptionDao.findGroupsByProductId(productId);
        for (ProductOptionGroup group : groups) {
            group.setOptionValues(productOptionDao.findValuesByGroupId(group.getId()));
        }
        return groups;
    }

    public ProductOptionGroup addOptionGroup(int productId, String groupName, String selectionType,
                                             boolean required, int minSelect, int maxSelect)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.MASTER_PRODUCT);
        ValidationUtil.requirePositiveId(productId, "produk");

        productDao.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan ID " + productId + " tidak ditemukan."));

        String cleanGroupName = ValidationUtil.requireNonBlank(groupName, "Nama kelompok pilihan");
        String normalizedType = validateOptionGroupConfig(selectionType, required, minSelect, maxSelect);

        ProductOptionGroup group = new ProductOptionGroup(
                productId, cleanGroupName, normalizedType, required, minSelect, maxSelect);
        return productOptionDao.saveGroup(group);
    }

    public ProductOptionValue addOptionValue(int groupId, String optionName,
                                             BigDecimal additionalPrice, boolean active)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.MASTER_PRODUCT);
        ValidationUtil.requirePositiveId(groupId, "kelompok pilihan");

        productOptionDao.findGroupById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Kelompok pilihan dengan ID " + groupId + " tidak ditemukan."));

        String cleanOptionName = ValidationUtil.requireNonBlank(optionName, "Nama pilihan menu");
        ValidationUtil.requireNonNegative(additionalPrice, "Biaya tambahan pilihan");

        ProductOptionValue value = new ProductOptionValue(groupId, cleanOptionName, additionalPrice, active);
        return productOptionDao.saveValue(value);
    }

    /**
     * Memvalidasi pilihan opsi menu yang dipilih saat transaksi POS (BR-18)
     * dan mengembalikan daftar ProductOptionValue yang valid.
     */
    public List<ProductOptionValue> validateSelectedOptions(int productId, List<Integer> selectedOptionValueIds)
            throws AuthenticationException, ValidationException, ResourceNotFoundException {
        List<ProductOptionGroup> groups = getOptionGroupsForProduct(productId);
        Set<Integer> selectedIds = new HashSet<>();
        if (selectedOptionValueIds != null) {
            selectedIds.addAll(selectedOptionValueIds);
        }

        List<ProductOptionValue> resolvedSelections = new ArrayList<>();
        Set<Integer> matchedIds = new HashSet<>();

        for (ProductOptionGroup group : groups) {
            List<ProductOptionValue> groupSelected = new ArrayList<>();
            for (ProductOptionValue val : group.getOptionValues()) {
                if (selectedIds.contains(val.getId())) {
                    if (!val.isActive()) {
                        throw new ValidationException(
                                "Opsi '" + val.getOptionName() + "' pada '" + group.getGroupName() + "' sudah nonaktif.");
                    }
                    groupSelected.add(val);
                    matchedIds.add(val.getId());
                }
            }

            int count = groupSelected.size();
            if (group.isRequired() && count < Math.max(1, group.getMinSelect())) {
                throw new ValidationException(
                        "Pilihan '" + group.getGroupName() + "' wajib dipilih minimal "
                                + Math.max(1, group.getMinSelect()) + " opsi.");
            }
            if (count < group.getMinSelect()) {
                throw new ValidationException(
                        "Pilihan '" + group.getGroupName() + "' minimal " + group.getMinSelect() + " opsi.");
            }
            if (group.getMaxSelect() > 0 && count > group.getMaxSelect()) {
                throw new ValidationException(
                        "Pilihan '" + group.getGroupName() + "' maksimal " + group.getMaxSelect() + " opsi.");
            }
            resolvedSelections.addAll(groupSelected);
        }

        if (matchedIds.size() != selectedIds.size()) {
            throw new ValidationException("Terdapat pilihan opsi menu yang tidak terdaftar pada produk ini.");
        }

        return resolvedSelections;
    }

    private Category validateCategoryExists(int categoryId) throws ValidationException, ResourceNotFoundException {
        ValidationUtil.requirePositiveId(categoryId, "kategori");
        return categoryDao.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan ID " + categoryId + " tidak ditemukan."));
    }

    private void validateProductNumbers(BigDecimal price, int stock, int minStock) throws ValidationException {
        ValidationUtil.requireNonNegative(price, "Harga produk");
        ValidationUtil.requireNonNegative(stock, "Stok produk");
        ValidationUtil.requireNonNegative(minStock, "Stok minimum");
    }

    private String validateOptionGroupConfig(String selectionType, boolean required, int minSelect, int maxSelect)
            throws ValidationException {
        String normalized = ValidationUtil.requireNonBlank(selectionType, "Tipe pilihan").toUpperCase();
        if (!ProductOptionGroup.SELECTION_SINGLE.equals(normalized)
                && !ProductOptionGroup.SELECTION_MULTIPLE.equals(normalized)) {
            throw new ValidationException("Tipe pilihan harus SINGLE atau MULTIPLE.");
        }
        ValidationUtil.requireNonNegative(minSelect, "Minimum pilihan");
        ValidationUtil.requireNonNegative(maxSelect, "Maksimum pilihan");
        if (maxSelect < 1) {
            throw new ValidationException("Maksimum pilihan minimal 1.");
        }
        if (minSelect > maxSelect) {
            throw new ValidationException("Minimum pilihan tidak boleh lebih besar dari maksimum pilihan.");
        }
        if (required && minSelect < 1) {
            throw new ValidationException("Kelompok pilihan wajib harus memiliki minimum pilihan minimal 1.");
        }
        if (ProductOptionGroup.SELECTION_SINGLE.equals(normalized) && maxSelect > 1) {
            throw new ValidationException("Tipe pilihan SINGLE hanya boleh memiliki maksimum 1 pilihan.");
        }
        return normalized;
    }
}
