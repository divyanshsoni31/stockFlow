package com.stockflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PurchaseOrderRequest {

    @NotNull
    private UUID supplierId;

    @NotNull
    private UUID warehouseId;

    @FutureOrPresent
    private LocalDate expectedDate;

    @Size(max = 500)
    private String notes;

    @NotEmpty
    private List<@Valid PurchaseOrderLineRequest> lines;
}
