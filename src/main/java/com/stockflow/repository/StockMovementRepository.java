package com.stockflow.repository;

import com.stockflow.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    @EntityGraph(attributePaths = {"warehouse","product"})
    Page<StockMovement> findByWarehouseIdAndProductId(UUID warehouseId, UUID productId, Pageable pageable);

}
