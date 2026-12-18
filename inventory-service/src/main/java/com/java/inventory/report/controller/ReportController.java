package com.java.inventory.report.controller;

import com.java.inventory.report.dto.response.CategoryValuationResponse;
import com.java.inventory.report.dto.response.LowStockItemResponse;
import com.java.inventory.report.dto.response.StockMovementSummaryResponse;
import com.java.inventory.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Inventory analytics and reporting")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get active products below reorder point")
    public List<LowStockItemResponse> getLowStock() {
        return reportService.getLowStockProducts();
    }

    @GetMapping("/valuation-by-category")
    @Operation(summary = "Get stock units and total valuation grouped by category")
    public List<CategoryValuationResponse> getValuationByCategory() {
        return reportService.getValuationByCategory();
    }

    @GetMapping("/movement-summary")
    @Operation(summary = "Get aggregated stock movement summary per product")
    public List<StockMovementSummaryResponse> getMovementSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endDate) {
        return reportService.getMovementSummary(startDate, endDate);
    }
}