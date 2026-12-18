package com.java.procurement.goodsreceipt.repository;

import com.java.procurement.goodsreceipt.entity.GoodsReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, UUID> {
    boolean existsByGrnNumberIgnoreCase(String grnNumber);
}