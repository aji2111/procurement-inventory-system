package com.java.procurement.goodsreceipt.controller;

import com.java.procurement.goodsreceipt.dto.request.GoodsReceiptCreateRequest;
import com.java.procurement.goodsreceipt.dto.response.GoodsReceiptResponse;
import com.java.procurement.goodsreceipt.service.GoodsReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goods-receipts")
@Tag(name = "Goods Receipts", description = "Goods receipt note (GRN) and inventory stock-in sync")
public class GoodsReceiptController {

    private final GoodsReceiptService goodsReceiptService;

    public GoodsReceiptController(GoodsReceiptService goodsReceiptService) {
        this.goodsReceiptService = goodsReceiptService;
    }

    @PostMapping
    @Operation(summary = "Receive goods against approved PO and sync stock-in to inventory-service")
    public ResponseEntity<GoodsReceiptResponse> receiveGoods(@Valid @RequestBody GoodsReceiptCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goodsReceiptService.receiveGoods(request));
    }

    @GetMapping
    @Operation(summary = "List all goods receipts")
    public List<GoodsReceiptResponse> findAll() {
        return goodsReceiptService.findAll();
    }
}