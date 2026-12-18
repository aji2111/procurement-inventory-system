package com.java.inventory.stock.repository;

import com.java.inventory.enums.MovementType;
import com.java.inventory.stock.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    @Query("SELECT m FROM StockMovement m " +
            "WHERE m.product.id = :productId " +
            "AND (:movementType IS NULL OR m.movementType = :movementType) " +
            "AND (CAST(:startDate AS timestamp) IS NULL OR m.createdAt >= :startDate) " +
            "AND (CAST(:endDate AS timestamp) IS NULL OR m.createdAt <= :endDate)")
    Page<StockMovement> findHistory(
            @Param("productId") UUID productId,
            @Param("movementType") MovementType movementType,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate,
            Pageable pageable
    );
}