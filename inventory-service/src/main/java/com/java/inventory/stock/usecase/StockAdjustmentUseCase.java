package com.java.inventory.stock.usecase;

import com.java.inventory.enums.MovementType;
import com.java.inventory.exception.InvalidStockOperationException;
import com.java.inventory.product.entity.Product;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StockAdjustmentUseCase implements StockOperationUseCase {

    @Override
    public boolean supports(MovementType movementType) {
        return movementType == MovementType.ADJUSTMENT_IN || movementType == MovementType.ADJUSTMENT_OUT;
    }

    @Override
    public StockOperationResult execute(Product product, BigDecimal delta, String notes) {
        if (delta == null || delta.compareTo(BigDecimal.ZERO) == 0) {
            throw new InvalidStockOperationException("Adjustment quantity cannot be zero");
        }
        if (notes == null || notes.isBlank()) {
            throw new InvalidStockOperationException("Adjustment reason (notes) is required");
        }
        BigDecimal before = product.getCurrentStock();
        BigDecimal after = before.add(delta);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidStockOperationException("Adjustment would result in negative stock. Current: " + before + ", Delta: " + delta);
        }
        product.setCurrentStock(after);
        MovementType resolvedType = delta.compareTo(BigDecimal.ZERO) > 0
                ? MovementType.ADJUSTMENT_IN
                : MovementType.ADJUSTMENT_OUT;
        return new StockOperationResult(resolvedType, delta.abs(), before, after);
    }
}