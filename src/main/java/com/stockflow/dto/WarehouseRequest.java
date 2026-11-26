package com.stockflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarehouseRequest{

        @NotBlank
        @Size(max = 50)
        private String code;

        @NotBlank @Size(max = 150)
        private String name;

        @Size(max = 500)
        private String address;

}
