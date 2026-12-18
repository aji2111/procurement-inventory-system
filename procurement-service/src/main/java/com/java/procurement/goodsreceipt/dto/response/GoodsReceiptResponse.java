package com.java.procurement.goodsreceipt.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record GoodsReceiptResponse(
        UUID id,
        String grnNumber,
        UUID purchaseOrderId,
        String poNumber,
        String notes,
        String receivedBy,
        List<ItemResponse> items,
        OffsetDateTime createdAt
) {
    public record ItemResponse(
            UUID id,
            UUID productId,
            BigDecimal quantityReceived
    ) {}
}