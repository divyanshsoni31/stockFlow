package com.stockflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class TransferRequest {

    @NotNull
    private UUID fromWarehouseId;

    @NotNull
    private UUID toWarehouseId;

    @NotNull
    private UUID productId;

    @NotNull
    @Positive
    private Integer quantity;

    @Size(max = 500)
    private String notes;
}
