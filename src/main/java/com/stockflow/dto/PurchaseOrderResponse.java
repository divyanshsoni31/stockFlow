package com.stockflow.dto;

import com.stockflow.enums.PurchaseOrderStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PurchaseOrderResponse {

    private UUID id;
    private String poNumber;
    private UUID supplierId;
    private String supplierName;
    private UUID warehouseId;
    private String warehouseCode;
    private PurchaseOrderStatus status;
    private LocalDate expectedDate;
    private String notes;
    private BigDecimal totalAmount;
    private List<PurchaseOrderLineResponse> lines;
    private Instant orderedAt;
    private Instant receivedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
