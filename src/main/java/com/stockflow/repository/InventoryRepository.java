package com.stockflow.repository;

import com.stockflow.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @EntityGraph(attributePaths = {"warehouse","product"})
    Optional<Inventory> findByWarehouseIdAndProductId(UUID warehouseId,UUID productId);

    @EntityGraph(attributePaths = {"warehouse","product"})
    Page<Inventory> findByWarehouseId(UUID warehouseId, Pageable pageable);

    @EntityGraph(attributePaths = {"warehouse","product"})
    List<Inventory> findByProductId(UUID productId);

    @EntityGraph(attributePaths = {"warehouse","product"})
    @Query("""
    SELECT i FROM Inventory i
    WHERE (i.quantityOnHand - i.quantityReserved) <= i.product.reorderLevel
    AND i.product.active = true
    AND i.warehouse.active =true
""")
    List<Inventory> findLowStock();

}
