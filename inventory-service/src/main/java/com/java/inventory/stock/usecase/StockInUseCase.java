package com.java.inventory.stock.usecase;

import com.java.inventory.enums.MovementType;
import com.java.inventory.exception.InvalidStockOperationException;
import com.java.inventory.product.entity.Product;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StockInUseCase implements StockOperationUseCase {

    @Override
    public boolean supports(MovementType movementType) {
        return movementType == MovementType.STOCK_IN;
    }

    @Override
    public StockOperationResult execute(Product product, BigDecimal requestedQuantity, String notes) {
        if (requestedQuantity == null || requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockOperationException("Stock-in quantity must be greater than zero");
        }
        BigDecimal before = product.getCurrentStock();
        BigDecimal after = before.add(requestedQuantity);
        product.setCurrentStock(after);
        return new StockOperationResult(MovementType.STOCK_IN, requestedQuantity, before, after);
    }
}