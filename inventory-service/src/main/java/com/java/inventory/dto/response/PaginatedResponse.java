package com.java.inventory.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginatedResponse<T>(
        List<T> items,
        int page,
        int size
) {
    public static <T> PaginatedResponse<T> from(Page<T> pageData) {
        return new PaginatedResponse<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize()
        );
    }
}