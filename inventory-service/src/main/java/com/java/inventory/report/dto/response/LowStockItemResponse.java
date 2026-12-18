package com.java.inventory.report.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record LowStockItemResponse(
        UUID productId,
        String sku,
        String productName,
        String category,
        String supplierName,
        BigDecimal currentStock,
        BigDecimal reorderPoint,
        BigDecimal shortageQuantity
) {}