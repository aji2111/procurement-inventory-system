package com.java.inventory.report.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record StockMovementSummaryResponse(
        UUID productId,
        String sku,
        String productName,
        BigDecimal totalStockIn,
        BigDecimal totalStockOut,
        BigDecimal totalAdjustmentIn,
        BigDecimal totalAdjustmentOut
) {}