package com.java.inventory.product.service;


import com.java.inventory.dto.response.PaginatedResponse;
import com.java.inventory.exception.DuplicateResourceException;
import com.java.inventory.exception.ResourceNotFoundException;
import com.java.inventory.product.dto.request.ProductCreateRequest;
import com.java.inventory.product.dto.request.ProductUpdateRequest;
import com.java.inventory.product.dto.response.ProductResponse;
import com.java.inventory.product.entity.Product;
import com.java.inventory.product.mapper.ProductMapper;
import com.java.inventory.product.repository.ProductRepository;
import com.java.inventory.product.specification.ProductSpecification;
import com.java.inventory.supplier.entity.Supplier;
import com.java.inventory.supplier.service.SupplierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierService supplierService;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          SupplierService supplierService,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.supplierService = supplierService;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        }
        Supplier supplier = getActiveSupplier(request.supplierId());
        Product product = new Product();
        product.setSku(request.sku().trim());
        product.setName(request.name().trim());
        product.setCategory(request.category().trim());
        product.setUnit(request.unit().trim());
        product.setCurrentStock(request.currentStock() != null ? request.currentStock() : BigDecimal.ZERO);
        product.setReorderPoint(request.reorderPoint());
        product.setUnitPrice(request.unitPrice());
        product.setSupplier(supplier);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id) {
        return productMapper.toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public ProductResponse getBySku(String sku) {
        Product product = productRepository.findBySkuIgnoreCase(sku.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ProductResponse> search(String keyword,
                                                String category,
                                                UUID supplierId,
                                                Boolean active,
                                                com.java.inventory.dto.request.PaginatedRequest pagination) {
        return PaginatedResponse.from(
                productRepository.findAll(
                        ProductSpecification.filter(keyword, category, supplierId, active),
                        pagination.toPageable()
                ).map(productMapper::toResponse)
        );
    }

    @Transactional
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = findEntity(id);
        Supplier supplier = getActiveSupplier(request.supplierId());
        product.setName(request.name().trim());
        product.setCategory(request.category().trim());
        product.setUnit(request.unit().trim());
        product.setReorderPoint(request.reorderPoint());
        product.setUnitPrice(request.unitPrice());
        product.setSupplier(supplier);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void softDelete(UUID id) {
        Product product = findEntity(id);
        product.setActive(false);
        productRepository.save(product);
    }

    public Product findEntity(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Supplier getActiveSupplier(UUID supplierId) {
        Supplier supplier = supplierService.findEntity(supplierId);
        if (!supplier.isActive()) {
            throw new IllegalStateException("Supplier is inactive: " + supplierId);
        }
        return supplier;
    }
}
