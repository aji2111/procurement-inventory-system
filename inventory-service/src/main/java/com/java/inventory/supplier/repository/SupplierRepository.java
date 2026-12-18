package com.java.inventory.supplier.repository;

import com.java.inventory.supplier.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    boolean existsBySupplierCodeIgnoreCase(String supplierCode);

    @Query("SELECT s FROM Supplier s " +
            "WHERE (:active IS NULL OR s.active = :active) " +
            "AND (:keyword IS NULL " +
            "OR LOWER(s.companyName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) " +
            "OR LOWER(s.supplierCode) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))")
    Page<Supplier> search(
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable
    );
}