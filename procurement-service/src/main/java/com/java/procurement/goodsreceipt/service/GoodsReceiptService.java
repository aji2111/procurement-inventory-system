package com.java.procurement.goodsreceipt.service;

import com.java.procurement.client.InventoryClient;
import com.java.procurement.enums.PurchaseOrderStatus;
import com.java.procurement.exception.DuplicateResourceException;
import com.java.procurement.exception.ResourceNotFoundException;
import com.java.procurement.goodsreceipt.dto.request.GoodsReceiptCreateRequest;
import com.java.procurement.goodsreceipt.dto.response.GoodsReceiptResponse;
import com.java.procurement.goodsreceipt.entity.GoodsReceipt;
import com.java.procurement.goodsreceipt.entity.GoodsReceiptItem;
import com.java.procurement.goodsreceipt.repository.GoodsReceiptRepository;
import com.java.procurement.purchaseorder.entity.PurchaseOrder;
import com.java.procurement.purchaseorder.entity.PurchaseOrderItem;
import com.java.procurement.purchaseorder.service.PurchaseOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GoodsReceiptService {

    private final GoodsReceiptRepository goodsReceiptRepository;
    private final PurchaseOrderService purchaseOrderService;
    private final InventoryClient inventoryClient;

    public GoodsReceiptService(GoodsReceiptRepository goodsReceiptRepository,
                               PurchaseOrderService purchaseOrderService,
                               InventoryClient inventoryClient) {
        this.goodsReceiptRepository = goodsReceiptRepository;
        this.purchaseOrderService = purchaseOrderService;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public GoodsReceiptResponse receiveGoods(GoodsReceiptCreateRequest request) {
        if (goodsReceiptRepository.existsByGrnNumberIgnoreCase(request.grnNumber())) {
            throw new DuplicateResourceException("GRN number already exists: " + request.grnNumber());
        }

        PurchaseOrder po = purchaseOrderService.findEntity(request.purchaseOrderId());
        if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalStateException("Goods can only be received for APPROVED or PARTIALLY_RECEIVED purchase orders");
        }

        GoodsReceipt grn = new GoodsReceipt();
        grn.setGrnNumber(request.grnNumber().trim());
        grn.setPurchaseOrder(po);
        grn.setNotes(request.notes());
        grn.setReceivedBy(request.receivedBy());

        for (GoodsReceiptCreateRequest.ItemRequest reqItem : request.items()) {
            PurchaseOrderItem poItem = po.getItems().stream()
                    .filter(i -> i.getProductId().equals(reqItem.productId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found in PO: " + reqItem.productId()));

            BigDecimal newReceived = poItem.getReceivedQuantity().add(reqItem.quantityReceived());
            if (newReceived.compareTo(poItem.getQuantity()) > 0) {
                throw new IllegalStateException("Received quantity exceeds ordered quantity for product: " + reqItem.productId());
            }

            poItem.setReceivedQuantity(newReceived);

            GoodsReceiptItem grnItem = new GoodsReceiptItem();
            grnItem.setProductId(reqItem.productId());
            grnItem.setQuantityReceived(reqItem.quantityReceived());
            grn.addItem(grnItem);
        }

        boolean allReceived = po.getItems().stream()
                .allMatch(i -> i.getReceivedQuantity().compareTo(i.getQuantity()) >= 0);
        po.setStatus(allReceived ? PurchaseOrderStatus.COMPLETED : PurchaseOrderStatus.PARTIALLY_RECEIVED);

        GoodsReceipt saved = goodsReceiptRepository.save(grn);

        for (GoodsReceiptItem item : saved.getItems()) {
            inventoryClient.stockIn(
                    item.getProductId(),
                    item.getQuantityReceived(),
                    saved.getGrnNumber(),
                    "Goods receipt for PO " + po.getPoNumber(),
                    saved.getReceivedBy()
            );
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<GoodsReceiptResponse> findAll() {
        return goodsReceiptRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private GoodsReceiptResponse toResponse(GoodsReceipt grn) {
        List<GoodsReceiptResponse.ItemResponse> items = grn.getItems().stream()
                .map(i -> new GoodsReceiptResponse.ItemResponse(
                        i.getId(),
                        i.getProductId(),
                        i.getQuantityReceived()
                ))
                .toList();

        return new GoodsReceiptResponse(
                grn.getId(),
                grn.getGrnNumber(),
                grn.getPurchaseOrder().getId(),
                grn.getPurchaseOrder().getPoNumber(),
                grn.getNotes(),
                grn.getReceivedBy(),
                items,
                grn.getCreatedAt()
        );
    }
}