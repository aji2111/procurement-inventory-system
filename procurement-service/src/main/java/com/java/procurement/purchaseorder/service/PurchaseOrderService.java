package com.java.procurement.purchaseorder.service;

import com.java.procurement.client.InventoryClient;
import com.java.procurement.enums.PurchaseOrderStatus;
import com.java.procurement.exception.DuplicateResourceException;
import com.java.procurement.exception.ResourceNotFoundException;
import com.java.procurement.purchaseorder.dto.request.PurchaseOrderCreateRequest;
import com.java.procurement.purchaseorder.dto.response.PurchaseOrderResponse;
import com.java.procurement.purchaseorder.entity.PurchaseOrder;
import com.java.procurement.purchaseorder.entity.PurchaseOrderItem;
import com.java.procurement.purchaseorder.repository.PurchaseOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final InventoryClient inventoryClient;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository, InventoryClient inventoryClient) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public PurchaseOrderResponse create(PurchaseOrderCreateRequest request) {
        if (purchaseOrderRepository.existsByPoNumberIgnoreCase(request.poNumber())) {
            throw new DuplicateResourceException("PO number already exists: " + request.poNumber());
        }

        inventoryClient.validateSupplier(request.supplierId());

        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber(request.poNumber().trim());
        po.setSupplierId(request.supplierId());
        po.setStatus(PurchaseOrderStatus.DRAFT);
        po.setNotes(request.notes());
        po.setCreatedBy(request.createdBy());

        BigDecimal total = BigDecimal.ZERO;
        for (PurchaseOrderCreateRequest.ItemRequest itemReq : request.items()) {
            inventoryClient.validateProduct(itemReq.productId());
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setProductId(itemReq.productId());
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(itemReq.unitPrice());
            po.addItem(item);
            total = total.add(itemReq.quantity().multiply(itemReq.unitPrice()));
        }
        po.setTotalAmount(total);

        return toResponse(purchaseOrderRepository.save(po));
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> findAll() {
        return purchaseOrderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public PurchaseOrderResponse approve(UUID id) {
        PurchaseOrder po = findEntity(id);
        if (po.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT purchase orders can be approved");
        }
        po.setStatus(PurchaseOrderStatus.APPROVED);
        return toResponse(purchaseOrderRepository.save(po));
    }

    @Transactional
    public PurchaseOrderResponse cancel(UUID id) {
        PurchaseOrder po = findEntity(id);
        if (po.getStatus() == PurchaseOrderStatus.COMPLETED || po.getStatus() == PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalStateException("Cannot cancel purchase order that has received items");
        }
        po.setStatus(PurchaseOrderStatus.CANCELLED);
        return toResponse(purchaseOrderRepository.save(po));
    }

    public PurchaseOrder findEntity(UUID id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + id));
    }

    private PurchaseOrderResponse toResponse(PurchaseOrder po) {
        List<PurchaseOrderResponse.ItemResponse> items = po.getItems().stream()
                .map(i -> new PurchaseOrderResponse.ItemResponse(
                        i.getId(),
                        i.getProductId(),
                        i.getQuantity(),
                        i.getReceivedQuantity(),
                        i.getUnitPrice()
                ))
                .toList();

        return new PurchaseOrderResponse(
                po.getId(),
                po.getPoNumber(),
                po.getSupplierId(),
                po.getStatus(),
                po.getTotalAmount(),
                po.getNotes(),
                po.getCreatedBy(),
                items,
                po.getCreatedAt(),
                po.getUpdatedAt()
        );
    }
}