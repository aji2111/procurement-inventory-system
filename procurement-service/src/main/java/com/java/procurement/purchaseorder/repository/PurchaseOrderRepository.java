package com.java.procurement.purchaseorder.repository;

import com.java.procurement.purchaseorder.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    boolean existsByPoNumberIgnoreCase(String poNumber);
}