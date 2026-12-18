package com.java.inventory.report.service;

import com.java.inventory.product.entity.Product;
import com.java.inventory.product.repository.ProductRepository;
import com.java.inventory.report.dto.response.CategoryValuationResponse;
import com.java.inventory.report.dto.response.LowStockItemResponse;
import com.java.inventory.report.dto.response.StockMovementSummaryResponse;
import com.java.inventory.report.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final ReportRepository reportRepository;

    public ReportService(ProductRepository productRepository, ReportRepository reportRepository) {
        this.productRepository = productRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public List<LowStockItemResponse> getLowStockProducts() {
        return productRepository.findAllByActiveTrue().stream()
                .filter(p -> p.getCurrentStock().compareTo(p.getReorderPoint()) < 0)
                .sorted(Comparator.comparing(Product::getCurrentStock))
                .map(p -> new LowStockItemResponse(
                        p.getId(),
                        p.getSku(),
                        p.getName(),
                        p.getCategory(),
                        p.getSupplier().getCompanyName(),
                        p.getCurrentStock(),
                        p.getReorderPoint(),
                        p.getReorderPoint().subtract(p.getCurrentStock())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryValuationResponse> getValuationByCategory() {
        Map<String, List<Product>> grouped = productRepository.findAllByActiveTrue().stream()
                .collect(Collectors.groupingBy(Product::getCategory));

        return grouped.entrySet().stream()
                .map(entry -> {
                    List<Product> products = entry.getValue();
                    BigDecimal totalUnits = products.stream()
                            .map(Product::getCurrentStock)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalValuation = products.stream()
                            .map(p -> p.getCurrentStock().multiply(p.getUnitPrice()))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new CategoryValuationResponse(
                            entry.getKey(),
                            products.size(),
                            totalUnits,
                            totalValuation
                    );
                })
                .sorted(Comparator.comparing(CategoryValuationResponse::totalValuation).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementSummaryResponse> getMovementSummary(OffsetDateTime startDate, OffsetDateTime endDate) {
        return reportRepository.getMovementSummary(startDate, endDate);
    }
}