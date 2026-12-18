package com.java.inventory.product.specification;

import com.java.inventory.product.entity.Product;
import org.springframework.data.jpa.domain.Specification;
import java.util.UUID;

public final class ProductSpecification {

    private ProductSpecification() {}

    public static Specification<Product> filter(String keyword, String category, UUID supplierId, Boolean active) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("sku")), pattern)
                ));
            }
            if (category != null && !category.isBlank()) {
                predicates = cb.and(predicates, cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (supplierId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("supplier").get("id"), supplierId));
            }
            if (active != null) {
                predicates = cb.and(predicates, cb.equal(root.get("active"), active));
            }
            return predicates;
        };
    }
}