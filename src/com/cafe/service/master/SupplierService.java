package com.cafe.service.master;

import com.cafe.service.auth.AuthService;

import com.cafe.dao.SupplierDao;
import com.cafe.exception.AuthenticationException;
import com.cafe.exception.DataIntegrityException;
import com.cafe.exception.DuplicateDataException;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.exception.UnauthorizedAccessException;
import com.cafe.exception.ValidationException;
import com.cafe.model.user.Feature;
import com.cafe.model.master.Supplier;
import com.cafe.util.ValidationUtil;

import java.util.List;
import java.util.Objects;

/**
 * Service CRUD dan validasi data master supplier.
 */
public class SupplierService {
    private final SupplierDao supplierDao;
    private final AuthService authService;

    public SupplierService(SupplierDao supplierDao, AuthService authService) {
        this.supplierDao = Objects.requireNonNull(supplierDao, "SupplierDao tidak boleh null");
        this.authService = Objects.requireNonNull(authService, "AuthService tidak boleh null");
    }

    public List<Supplier> getAllSuppliers() throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);
        return supplierDao.findAll();
    }

    public List<Supplier> searchSuppliers(String keyword)
            throws AuthenticationException, UnauthorizedAccessException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);
        if (keyword == null || keyword.isBlank()) {
            return supplierDao.findAll();
        }
        return supplierDao.search(keyword.trim());
    }

    public Supplier getSupplierById(int id)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, ResourceNotFoundException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);
        ValidationUtil.requirePositiveId(id, "supplier");
        return supplierDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier dengan ID " + id + " tidak ditemukan."));
    }

    public Supplier createSupplier(String name, String phone, String address)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);

        String cleanName = ValidationUtil.requireNonBlank(name, "Nama supplier");
        String cleanPhone = ValidationUtil.validatePhone(phone, "Nomor telepon");
        String cleanAddress = ValidationUtil.requireNonBlank(address, "Alamat supplier");

        if (supplierDao.existsByName(cleanName)) {
            throw new DuplicateDataException("Supplier '" + cleanName + "' sudah terdaftar.");
        }

        Supplier supplier = new Supplier(cleanName, cleanPhone, cleanAddress);
        return supplierDao.save(supplier);
    }

    public Supplier updateSupplier(int id, String name, String phone, String address)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DuplicateDataException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);
        ValidationUtil.requirePositiveId(id, "supplier");

        Supplier existing = supplierDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier dengan ID " + id + " tidak ditemukan."));

        String cleanName = ValidationUtil.requireNonBlank(name, "Nama supplier");
        String cleanPhone = ValidationUtil.validatePhone(phone, "Nomor telepon");
        String cleanAddress = ValidationUtil.requireNonBlank(address, "Alamat supplier");

        if (supplierDao.existsByNameAndNotId(cleanName, id)) {
            throw new DuplicateDataException("Supplier '" + cleanName + "' sudah digunakan.");
        }

        existing.setName(cleanName);
        existing.setPhone(cleanPhone);
        existing.setAddress(cleanAddress);
        supplierDao.update(existing);
        return existing;
    }

    public void deleteSupplier(int id)
            throws AuthenticationException, UnauthorizedAccessException, ValidationException,
            ResourceNotFoundException, DataIntegrityException {
        authService.requireAccess(Feature.MASTER_SUPPLIER);
        ValidationUtil.requirePositiveId(id, "supplier");

        supplierDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier dengan ID " + id + " tidak ditemukan."));

        if (supplierDao.hasPurchases(id)) {
            throw new DataIntegrityException(
                    "Supplier tidak dapat dihapus karena sudah memiliki riwayat transaksi pembelian.");
        }

        supplierDao.deleteById(id);
    }
}
