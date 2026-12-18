package com.java.inventory.product.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductCreateRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 50)
        String sku,

        @NotBlank(message = "Product name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Category is required")
        @Size(max = 100)
        String category,

        @NotBlank(message = "Unit is required")
        @Size(max = 30)
        String unit,

        @DecimalMin(value = "0.000", message = "Initial stock cannot be negative")
        BigDecimal currentStock,

        @NotNull(message = "Reorder point is required")
        @DecimalMin(value = "0.000", message = "Reorder point cannot be negative")
        BigDecimal reorderPoint,

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.01", message = "Unit price must be greater than zero")
        BigDecimal unitPrice,

        @NotNull(message = "Supplier ID is required")
        UUID supplierId
) {}
