package com.stockflow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PurchaseOrderLineResponse {

    private UUID productId;
    private String productSku;
    private String productName;
    private int quantity;
    private BigDecimal unitCost;
    private BigDecimal lineTotal;
}
