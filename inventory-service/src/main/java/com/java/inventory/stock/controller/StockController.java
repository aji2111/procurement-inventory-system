package com.java.inventory.stock.controller;


import com.java.inventory.enums.MovementType;
import com.java.inventory.stock.dto.request.StockOperationRequest;
import com.java.inventory.stock.dto.response.StockAvailabilityResponse;
import com.java.inventory.stock.dto.response.StockMovementResponse;
import com.java.inventory.stock.service.StockService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.java.inventory.dto.request.PaginatedRequest;
import com.java.inventory.dto.response.PaginatedResponse;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventory", description = "Stock operations, availability, and movement history")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/{productId}/stock-in")
    @Operation(summary = "Add stock")
    public StockMovementResponse stockIn(@PathVariable UUID productId, @Valid @RequestBody StockOperationRequest request) {
        return stockService.stockIn(productId, request);
    }

    @PostMapping("/{productId}/stock-out")
    @Operation(summary = "Deduct stock")
    public StockMovementResponse stockOut(@PathVariable UUID productId, @Valid @RequestBody StockOperationRequest request) {
        return stockService.stockOut(productId, request);
    }

    @PostMapping("/{productId}/adjustment")
    @Operation(summary = "Adjust stock (+/- non-zero)")
    public StockMovementResponse adjustStock(@PathVariable UUID productId, @Valid @RequestBody StockOperationRequest request) {
        return stockService.adjustStock(productId, request);
    }

    @GetMapping("/{productId}/availability")
    @Operation(summary = "Get stock availability status")
    public StockAvailabilityResponse getAvailability(@PathVariable UUID productId) {
        return stockService.getAvailability(productId);
    }

    @GetMapping("/{productId}/movements")
    @Operation(summary = "Get paginated stock movement history")
    public PaginatedResponse<StockMovementResponse> getHistory(
            @PathVariable UUID productId,
            @RequestParam(required = false) MovementType movementType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endDate,
            @ParameterObject @Valid @ModelAttribute PaginatedRequest pagination) {
        return stockService.getMovementHistory(productId, movementType, startDate, endDate, pagination);
    }
}