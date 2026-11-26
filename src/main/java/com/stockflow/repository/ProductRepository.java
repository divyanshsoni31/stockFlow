package com.stockflow.repository;

import com.stockflow.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsBySku(String sku);

    @Query("""
        SELECT p FROM Product p WHERE
        (LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(p.sku) LIKE LOWER(CONCAT('%',:search,'%')))
            AND (:active IS NULL OR p.active = :active)
    """)
    Page<Product> search(@Param("search") String search, @Param("active") Boolean active, Pageable pageable);
}
