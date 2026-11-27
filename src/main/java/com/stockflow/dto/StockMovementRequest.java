package com.stockflow.dto;

import com.stockflow.enums.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class StockMovementRequest {

    @NotNull
    private UUID warehouseId;

    @NotNull
    private UUID productId;

    @NotNull
    private MovementType movementType;

    @NotNull
    private Integer quantityDelta;

    @Size(max = 500)
    private String notes;

}
