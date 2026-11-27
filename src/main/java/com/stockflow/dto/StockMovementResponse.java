package com.stockflow.dto;

import com.stockflow.enums.MovementType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class StockMovementResponse {

    private UUID id;
    private UUID warehouseId;
    private String warehouseCode;
    private UUID productId;
    private String productSku;
    private MovementType movementType;
    private int quantityDelta;
    private String referenceType;
    private UUID referenceId;
    private String notes;
    private Instant createdAt;

}
