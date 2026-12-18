package com.java.inventory.supplier.controller;


import com.java.inventory.supplier.dto.request.SupplierRequest;
import com.java.inventory.supplier.dto.response.SupplierResponse;
import com.java.inventory.supplier.service.SupplierService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import com.java.inventory.dto.request.PaginatedRequest;
import com.java.inventory.dto.response.PaginatedResponse;

@RestController
@RequestMapping("/api/suppliers")
@Tag(name = "Suppliers", description = "Supplier master data management")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @PostMapping
    @Operation(summary = "Create supplier")
    public ResponseEntity<SupplierResponse> create(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID")
    public SupplierResponse getById(@PathVariable UUID id) {
        return supplierService.getById(id);
    }

    @GetMapping
    @Operation(summary = "List and search suppliers")
    public PaginatedResponse<SupplierResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active,
            @ParameterObject @Valid @ModelAttribute PaginatedRequest pagination) {
        return supplierService.search(keyword, active, pagination);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update supplier")
    public SupplierResponse update(@PathVariable UUID id, @Valid @RequestBody SupplierRequest request) {
        return supplierService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate supplier")
    public void deactivate(@PathVariable UUID id) {
        supplierService.deactivate(id);
    }
}