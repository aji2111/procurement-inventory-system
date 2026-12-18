package com.java.procurement.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class InventoryClient {

    private final RestClient inventoryRestClient;

    public InventoryClient(RestClient inventoryRestClient) {
        this.inventoryRestClient = inventoryRestClient;
    }

    public void validateSupplier(UUID supplierId) {
        inventoryRestClient.get()
                .uri("/api/suppliers/{id}", supplierId)
                .retrieve()
                .toBodilessEntity();
    }

    public void validateProduct(UUID productId) {
        inventoryRestClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .toBodilessEntity();
    }

    public void stockIn(UUID productId, BigDecimal quantity, String referenceNumber, String notes, String performedBy) {
        StockInPayload payload = new StockInPayload(quantity, referenceNumber, notes, performedBy);
        inventoryRestClient.post()
                .uri("/api/inventory/{productId}/stock-in", productId)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    public record StockInPayload(
            BigDecimal quantity,
            String referenceNumber,
            String notes,
            String performedBy
    ) {}
}