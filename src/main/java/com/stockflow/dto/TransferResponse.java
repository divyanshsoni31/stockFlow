package com.stockflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class TransferResponse {

    private UUID transferId;
    private InventoryResponse source;
    private InventoryResponse destination;

}
