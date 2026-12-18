package com.java.inventory.stock.usecase;

import com.java.inventory.enums.MovementType;
import com.java.inventory.product.entity.Product;
import java.math.BigDecimal;

public interface StockOperationUseCase {
    boolean supports(MovementType movementType);
    StockOperationResult execute(Product product, BigDecimal requestedQuantity, String notes);
}