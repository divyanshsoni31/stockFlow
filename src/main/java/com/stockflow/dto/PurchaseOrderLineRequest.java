package com.stockflow.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PurchaseOrderLineRequest {

    @NotNull
    private UUID productId;

    @NotNull @Positive
    private Integer quantity;

    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2)
    private BigDecimal unitCost;
}
