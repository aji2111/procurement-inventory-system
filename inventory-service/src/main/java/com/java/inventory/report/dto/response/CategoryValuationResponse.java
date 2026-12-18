package com.java.inventory.report.dto.response;

import java.math.BigDecimal;

public record CategoryValuationResponse(
        String category,
        long productCount,
        BigDecimal totalStockUnits,
        BigDecimal totalValuation
) {}