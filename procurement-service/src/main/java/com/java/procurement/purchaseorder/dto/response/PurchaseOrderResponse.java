package com.java.procurement.purchaseorder.dto.response;

import com.java.procurement.enums.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PurchaseOrderResponse(
        UUID id,
        String poNumber,
        UUID supplierId,
        PurchaseOrderStatus status,
        BigDecimal totalAmount,
        String notes,
        String createdBy,
        List<ItemResponse> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public record ItemResponse(
            UUID id,
            UUID productId,
            BigDecimal quantity,
            BigDecimal receivedQuantity,
            BigDecimal unitPrice
    ) {}
}