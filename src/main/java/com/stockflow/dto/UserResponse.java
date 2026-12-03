package com.stockflow.dto;

import com.stockflow.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class UserResponse {

    private UUID id;
    private String email;
    private String fullName;
    private Role role;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
