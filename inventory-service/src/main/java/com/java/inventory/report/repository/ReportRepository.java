package com.java.inventory.report.repository;

import com.java.inventory.report.dto.response.StockMovementSummaryResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public class ReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<StockMovementSummaryResponse> getMovementSummary(OffsetDateTime startDate, OffsetDateTime endDate) {
        String sql = "SELECT p.id, p.sku, p.name, " +
                "COALESCE(SUM(CASE WHEN sm.movement_type = 'STOCK_IN' THEN sm.quantity ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN sm.movement_type = 'STOCK_OUT' THEN sm.quantity ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN sm.movement_type = 'ADJUSTMENT_IN' THEN sm.quantity ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN sm.movement_type = 'ADJUSTMENT_OUT' THEN sm.quantity ELSE 0 END), 0) " +
                "FROM products p " +
                "LEFT JOIN stock_movements sm ON sm.product_id = p.id " +
                "AND (CAST(:startDate AS timestamptz) IS NULL OR sm.created_at >= :startDate) " +
                "AND (CAST(:endDate AS timestamptz) IS NULL OR sm.created_at <= :endDate) " +
                "WHERE p.active = true " +
                "GROUP BY p.id, p.sku, p.name " +
                "ORDER BY p.name ASC";

        List<Object[]> rows = entityManager.createNativeQuery(sql)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();

        return rows.stream()
                .map(row -> new StockMovementSummaryResponse(
                        (UUID) row[0],
                        (String) row[1],
                        (String) row[2],
                        (BigDecimal) row[3],
                        (BigDecimal) row[4],
                        (BigDecimal) row[5],
                        (BigDecimal) row[6]
                ))
                .toList();
    }
}