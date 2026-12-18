package com.java.inventory.product.mapper;

import com.java.inventory.product.dto.response.ProductResponse;
import com.java.inventory.product.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getUnit(),
                product.getCurrentStock(),
                product.getReorderPoint(),
                product.getUnitPrice(),
                product.getSupplier().getId(),
                product.getSupplier().getCompanyName(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}