package com.java.inventory.stock.dto.response;

import com.java.inventory.enums.MovementType;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StockMovementResponse(
        UUID id,
        UUID productId,
        MovementType movementType,
        BigDecimal quantity,
        BigDecimal stockBefore,
        BigDecimal stockAfter,
        String referenceNumber,
        String notes,
        String performedBy,
        OffsetDateTime createdAt
) {}