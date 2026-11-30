package com.cafe.service.master;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.CategoryDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.DataIntegrityException;
import com.cafe.exception.DuplicateDataException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.master.Category;
import com.cafe.model.user.Feature;
import com.cafe.util.ValidationUtil;

import java.util.List;
import java.util.Objects;

/**
 * Service CRUD dan validasi data master kategori produk.
 */
public class CategoryService {
    private final CategoryDao categoryDao;
    private final AuthService authService;

    public CategoryService(CategoryDao categoryDao, AuthService authService) {
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    public List<Category> getAllCategories() throws AuthenticationException {
        authService.requireAuthenticated();
        return categoryDao.findAll();
    }

    public List<Category> searchCategories(String keyword) throws AuthenticationException {
        authService.requireAuthenticated();
        if (keyword == null || keyword.isBlank()) {
            return categoryDao.findAll();
        }
        return categoryDao.search(keyword.trim());
    }

    public Category getCategoryById(int id)
            throws AuthenticationException, ValidationException, ResourceNotFoundException {
        authService.requireAuthenticated();
        ValidationUtil.requirePositiveId(id, "kategori");
        return categoryDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan ID " + id + " tidak ditemukan."));
    }

    public Category createCategory(String name, String description)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_CATEGORY);

        String cleanName = ValidationUtil.requireNonBlank(name, "Nama kategori");
        String cleanDesc = description != null ? description.trim() : "";

        if (categoryDao.existsByName(cleanName)) {
            throw new DuplicateDataException("Kategori '" + cleanName + "' sudah ada.");
        }

        Category category = new Category(cleanName, cleanDesc);
        return categoryDao.save(category);
    }

    public Category updateCategory(int id, String name, String description)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_CATEGORY);
        ValidationUtil.requirePositiveId(id, "kategori");

        Category existing = categoryDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan ID " + id + " tidak ditemukan."));

        String cleanName = ValidationUtil.requireNonBlank(name, "Nama kategori");
        String cleanDesc = description != null ? description.trim() : "";

        if (categoryDao.existsByNameAndNotId(cleanName, id)) {
            throw new DuplicateDataException("Kategori '" + cleanName + "' sudah digunakan.");
        }

        existing.setName(cleanName);
        existing.setDescription(cleanDesc);
        categoryDao.update(existing);
        return existing;
    }

    public void deleteCategory(int id)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DataIntegrityException {
        authService.requireAccess(Feature.MASTER_CATEGORY);
        ValidationUtil.requirePositiveId(id, "kategori");

        categoryDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan ID " + id + " tidak ditemukan."));

        if (categoryDao.isUsedByProducts(id)) {
            throw new DataIntegrityException("Kategori tidak dapat dihapus karena masih digunakan oleh produk.");
        }

        categoryDao.deleteById(id);
    }
}
