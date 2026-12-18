package com.java.inventory.stock.service;


import com.java.inventory.enums.MovementType;
import com.java.inventory.enums.StockAvailabilityStatus;
import com.java.inventory.exception.InvalidStockOperationException;
import com.java.inventory.exception.ResourceNotFoundException;
import com.java.inventory.product.entity.Product;
import com.java.inventory.product.repository.ProductRepository;
import com.java.inventory.stock.dto.request.StockOperationRequest;
import com.java.inventory.stock.dto.response.StockAvailabilityResponse;
import com.java.inventory.stock.dto.response.StockMovementResponse;
import com.java.inventory.stock.entity.StockMovement;
import com.java.inventory.stock.mapper.StockMovementMapper;
import com.java.inventory.stock.repository.StockMovementRepository;
import com.java.inventory.stock.usecase.StockOperationResult;
import com.java.inventory.stock.usecase.StockOperationUseCase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.java.inventory.dto.request.PaginatedRequest;
import com.java.inventory.dto.response.PaginatedResponse;

@Service
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final StockMovementMapper movementMapper;
    private final List<StockOperationUseCase> useCases;

    public StockService(ProductRepository productRepository,
                        StockMovementRepository movementRepository,
                        StockMovementMapper movementMapper,
                        List<StockOperationUseCase> useCases) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.movementMapper = movementMapper;
        this.useCases = useCases;
    }

    @Transactional
    public StockMovementResponse stockIn(UUID productId, StockOperationRequest request) {
        return executeOperation(productId, MovementType.STOCK_IN, request);
    }

    @Transactional
    public StockMovementResponse stockOut(UUID productId, StockOperationRequest request) {
        return executeOperation(productId, MovementType.STOCK_OUT, request);
    }

    @Transactional
    public StockMovementResponse adjustStock(UUID productId, StockOperationRequest request) {
        if (request.quantity() == null || request.quantity().compareTo(BigDecimal.ZERO) == 0) {
            throw new InvalidStockOperationException("Adjustment quantity cannot be zero");
        }
        MovementType type = request.quantity().compareTo(BigDecimal.ZERO) > 0
                ? MovementType.ADJUSTMENT_IN
                : MovementType.ADJUSTMENT_OUT;
        return executeOperation(productId, type, request);
    }

    @Transactional(readOnly = true)
    public StockAvailabilityResponse getAvailability(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        StockAvailabilityStatus status = resolveAvailabilityStatus(product.getCurrentStock(), product.getReorderPoint());
        boolean available = status != StockAvailabilityStatus.OUT_OF_STOCK;
        return new StockAvailabilityResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCurrentStock(),
                product.getReorderPoint(),
                status,
                available
        );
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<StockMovementResponse> getMovementHistory(UUID productId,
                                                                  MovementType movementType,
                                                                  OffsetDateTime startDate,
                                                                  OffsetDateTime endDate,
                                                                  PaginatedRequest pagination) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidStockOperationException("startDate must not be after endDate");
        }
        return PaginatedResponse.from(
                movementRepository.findHistory(productId, movementType, startDate, endDate, pagination.toPageable())
                        .map(movementMapper::toResponse)
        );
    }

    private StockMovementResponse executeOperation(UUID productId, MovementType type, StockOperationRequest request) {
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        if (!product.isActive()) {
            throw new InvalidStockOperationException("Cannot modify stock of inactive product: " + productId);
        }

        StockOperationUseCase useCase = useCases.stream()
                .filter(u -> u.supports(type))
                .findFirst()
                .orElseThrow(() -> new InvalidStockOperationException("Unsupported movement type: " + type));

        StockOperationResult result = useCase.execute(product, request.quantity(), request.notes());
        productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(result.movementType());
        movement.setQuantity(result.quantity());
        movement.setStockBefore(result.stockBefore());
        movement.setStockAfter(result.stockAfter());
        movement.setReferenceNumber(request.referenceNumber());
        movement.setNotes(request.notes());
        movement.setPerformedBy(request.performedBy());
        StockMovement saved = movementRepository.save(movement);

        log.info("Stock movement recorded productId={} type={} qty={} before={} after={} ref={}",
                productId, result.movementType(), result.quantity(),
                result.stockBefore(), result.stockAfter(), request.referenceNumber());

        return movementMapper.toResponse(saved);
    }

    public static StockAvailabilityStatus resolveAvailabilityStatus(BigDecimal currentStock, BigDecimal reorderPoint) {
        if (currentStock.compareTo(BigDecimal.ZERO) == 0) {
            return StockAvailabilityStatus.OUT_OF_STOCK;
        }
        if (currentStock.compareTo(reorderPoint) < 0) {
            return StockAvailabilityStatus.LOW_STOCK;
        }
        return StockAvailabilityStatus.NORMAL;
    }
}