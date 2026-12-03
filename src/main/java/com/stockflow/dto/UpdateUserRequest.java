package com.stockflow.dto;

import com.stockflow.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    @NotBlank @Size(max = 150)
    private String fullName;

    @NotNull
    private Role role;
}

