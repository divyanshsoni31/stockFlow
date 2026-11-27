package com.stockflow.entity;

import com.stockflow.enums.MovementType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;
import org.hibernate.validator.constraints.br.CPF;

import java.time.Instant;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "stock_movements")
@Getter
@Setter
@NoArgsConstructor
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "warehouse_id",nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id",nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private MovementType movementType;

    @Column(nullable = false)
    private int quantityDelta;

    @Column(length = 50)
    private String referenceType;

    private UUID referenceId;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(nullable = false,updatable = false)
    private Instant createdAt;
}
