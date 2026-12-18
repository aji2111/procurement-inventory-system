package com.java.inventory.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public record PaginatedRequest(
        @Min(value = 0, message = "Page must not be negative")
        Integer page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 100, message = "Size must not exceed 100")
        Integer size
) {
    public PaginatedRequest {
        if (page == null) page = 0;
        if (size == null) size = 10;
    }

    public Pageable toPageable() {
        return PageRequest.of(page, size);
    }
}