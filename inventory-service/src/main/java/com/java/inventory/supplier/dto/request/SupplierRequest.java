package com.java.inventory.supplier.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
        @NotBlank(message = "Supplier code is required")
        @Size(max = 50, message = "Supplier code must not exceed 50 characters")
        String supplierCode,

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must not exceed 150 characters")
        String companyName,

        @Size(max = 100)
        String contactPerson,

        @Email(message = "Email format is invalid")
        @Size(max = 150)
        String email,

        @Size(max = 30)
        String phone,

        String address
) {}