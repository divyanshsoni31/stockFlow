package com.stockflow.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class SupplierResponse {

    private UUID id;
    private String code;
    private String name;
    private String email;
    private String phone;
    private String address;
    private  boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
