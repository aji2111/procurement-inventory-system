package com.java.inventory.product.controller;

import com.java.inventory.dto.request.PaginatedRequest;
import com.java.inventory.dto.response.PaginatedResponse;
import com.java.inventory.product.dto.request.ProductCreateRequest;
import com.java.inventory.product.dto.request.ProductUpdateRequest;
import com.java.inventory.product.dto.response.ProductResponse;
import com.java.inventory.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product master data management")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @Operation(summary = "Create product")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ProductResponse getById(@PathVariable UUID id) {
        return productService.getById(id);
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    public ProductResponse getBySku(@PathVariable String sku) {
        return productService.getBySku(sku);
    }

    @GetMapping
    @Operation(summary = "List and filter products")
    public PaginatedResponse<ProductResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) UUID supplierId,
            @RequestParam(required = false) Boolean active,
            @ParameterObject @Valid @ModelAttribute PaginatedRequest pagination) {
        return productService.search(keyword, category, supplierId, active, pagination);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product (excludes current stock)")
    public ProductResponse update(@PathVariable UUID id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete product")
    public void softDelete(@PathVariable UUID id) {
        productService.softDelete(id);
    }
}