package com.java.inventory.stock.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StockOperationRequest(
        @NotNull(message = "Quantity is required")
        BigDecimal quantity,
        String referenceNumber,
        String notes,
        String performedBy
) {}