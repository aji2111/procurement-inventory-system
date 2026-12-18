package com.java.procurement.purchaseorder.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PurchaseOrderCreateRequest(
        @NotBlank String poNumber,
        @NotNull UUID supplierId,
        String notes,
        String createdBy,
        @NotEmpty List<@Valid ItemRequest> items
) {
    public record ItemRequest(
            @NotNull UUID productId,
            @NotNull @DecimalMin(value = "0.001") BigDecimal quantity,
            @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice
    ) {}
}