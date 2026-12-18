package com.java.inventory.stock.usecase;

import com.java.inventory.enums.MovementType;
import java.math.BigDecimal;

public record StockOperationResult(
        MovementType movementType,
        BigDecimal quantity,
        BigDecimal stockBefore,
        BigDecimal stockAfter
) {}