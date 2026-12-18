package com.java.procurement.purchaseorder.controller;

import com.java.procurement.purchaseorder.dto.request.PurchaseOrderCreateRequest;
import com.java.procurement.purchaseorder.dto.response.PurchaseOrderResponse;
import com.java.procurement.purchaseorder.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/purchase-orders")
@Tag(name = "Purchase Orders", description = "Purchase order management")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping
    @Operation(summary = "Create purchase order (DRAFT)")
    public ResponseEntity<PurchaseOrderResponse> create(@Valid @RequestBody PurchaseOrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(purchaseOrderService.create(request));
    }

    @GetMapping
    @Operation(summary = "List all purchase orders")
    public List<PurchaseOrderResponse> findAll() {
        return purchaseOrderService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase order by ID")
    public PurchaseOrderResponse getById(@PathVariable UUID id) {
        return purchaseOrderService.getById(id);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve purchase order")
    public PurchaseOrderResponse approve(@PathVariable UUID id) {
        return purchaseOrderService.approve(id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel purchase order")
    public PurchaseOrderResponse cancel(@PathVariable UUID id) {
        return purchaseOrderService.cancel(id);
    }
}