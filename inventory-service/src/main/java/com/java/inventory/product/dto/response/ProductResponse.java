package com.java.inventory.product.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String category,
        String unit,
        BigDecimal currentStock,
        BigDecimal reorderPoint,
        BigDecimal unitPrice,
        UUID supplierId,
        String supplierName,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}