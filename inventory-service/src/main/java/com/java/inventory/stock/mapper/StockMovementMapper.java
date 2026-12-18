package com.java.inventory.stock.mapper;

import com.java.inventory.stock.dto.response.StockMovementResponse;
import com.java.inventory.stock.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {
    public StockMovementResponse toResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getStockBefore(),
                movement.getStockAfter(),
                movement.getReferenceNumber(),
                movement.getNotes(),
                movement.getPerformedBy(),
                movement.getCreatedAt()
        );
    }
}