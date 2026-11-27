package com.stockflow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class InventoryResponse {

    private UUID id;
    private UUID warehouseId;
    private String warehouseCode;
    private UUID productId;
    private String productSku;
    private String productName;
    private int productReorderLevel;
    private int quantityOnHand;
    private int quantityReserved;
    private int quantityAvailable;
    private Instant updatedAt;

}
