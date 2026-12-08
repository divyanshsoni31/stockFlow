package com.stockflow.repository;

import com.stockflow.entity.PurchaseOrder;
import com.stockflow.enums.PurchaseOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

    Page<PurchaseOrder> findByStatus(PurchaseOrderStatus status, Pageable pageable);
}
