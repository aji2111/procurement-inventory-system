package com.java.inventory.supplier.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SupplierResponse(
        UUID id,
        String supplierCode,
        String companyName,
        String contactPerson,
        String email,
        String phone,
        String address,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}