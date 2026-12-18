package com.java.inventory.stock.dto.response;

import com.java.inventory.enums.StockAvailabilityStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record StockAvailabilityResponse(
        UUID productId,
        String sku,
        String productName,
        BigDecimal currentStock,
        BigDecimal reorderPoint,
        StockAvailabilityStatus status,
        boolean available
) {}