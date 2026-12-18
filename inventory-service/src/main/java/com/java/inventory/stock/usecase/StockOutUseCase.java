package com.java.inventory.stock.usecase;

import com.java.inventory.enums.MovementType;
import com.java.inventory.exception.InsufficientStockException;
import com.java.inventory.exception.InvalidStockOperationException;
import com.java.inventory.product.entity.Product;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StockOutUseCase implements StockOperationUseCase {

    @Override
    public boolean supports(MovementType movementType) {
        return movementType == MovementType.STOCK_OUT;
    }

    @Override
    public StockOperationResult execute(Product product, BigDecimal requestedQuantity, String notes) {
        if (requestedQuantity == null || requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockOperationException("Stock-out quantity must be greater than zero");
        }
        BigDecimal before = product.getCurrentStock();
        if (before.compareTo(BigDecimal.ZERO) == 0) {
            throw new InsufficientStockException("Product is out of stock. Available: 0, Requested: " + requestedQuantity);
        }
        if (requestedQuantity.compareTo(before) > 0) {
            throw new InsufficientStockException("Insufficient stock. Available: " + before + ", Requested: " + requestedQuantity);
        }
        BigDecimal after = before.subtract(requestedQuantity);
        product.setCurrentStock(after);
        return new StockOperationResult(MovementType.STOCK_OUT, requestedQuantity, before, after);
    }
}