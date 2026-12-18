package com.java.inventory.supplier.service;


import com.java.inventory.exception.DuplicateResourceException;
import com.java.inventory.exception.ResourceNotFoundException;
import com.java.inventory.product.repository.ProductRepository;
import com.java.inventory.supplier.dto.request.SupplierRequest;
import com.java.inventory.supplier.dto.response.SupplierResponse;
import com.java.inventory.supplier.entity.Supplier;
import com.java.inventory.supplier.mapper.SupplierMapper;
import com.java.inventory.supplier.repository.SupplierRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import com.java.inventory.dto.request.PaginatedRequest;
import com.java.inventory.dto.response.PaginatedResponse;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final SupplierMapper supplierMapper;

    public SupplierService(SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           SupplierMapper supplierMapper) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.supplierMapper = supplierMapper;
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        if (supplierRepository.existsBySupplierCodeIgnoreCase(request.supplierCode())) {
            throw new DuplicateResourceException("Supplier code already exists: " + request.supplierCode());
        }
        Supplier supplier = new Supplier();
        applyFields(supplier, request);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Transactional(readOnly = true)
    public SupplierResponse getById(UUID id) {
        return supplierMapper.toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SupplierResponse> search(String keyword, Boolean active, PaginatedRequest pagination) {
        String sanitized = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return PaginatedResponse.from(
                supplierRepository.search(sanitized, active, pagination.toPageable())
                        .map(supplierMapper::toResponse)
        );
    }

    @Transactional
    public SupplierResponse update(UUID id, SupplierRequest request) {
        Supplier supplier = findEntity(id);
        if (!supplier.getSupplierCode().equalsIgnoreCase(request.supplierCode())
                && supplierRepository.existsBySupplierCodeIgnoreCase(request.supplierCode())) {
            throw new DuplicateResourceException("Supplier code already exists: " + request.supplierCode());
        }
        applyFields(supplier, request);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public void deactivate(UUID id) {
        Supplier supplier = findEntity(id);
        if (productRepository.existsBySupplierIdAndActiveTrue(id)) {
            throw new IllegalStateException("Cannot deactivate supplier with active referenced products");
        }
        supplier.setActive(false);
        supplierRepository.save(supplier);
    }

    public Supplier findEntity(UUID id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
    }

    private void applyFields(Supplier supplier, SupplierRequest request) {
        supplier.setSupplierCode(request.supplierCode().trim());
        supplier.setCompanyName(request.companyName().trim());
        supplier.setContactPerson(request.contactPerson());
        supplier.setEmail(request.email());
        supplier.setPhone(request.phone());
        supplier.setAddress(request.address());
    }
}