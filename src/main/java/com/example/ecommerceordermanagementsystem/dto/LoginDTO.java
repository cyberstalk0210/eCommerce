package com.example.ecommerceordermanagementsystem.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginDTO {

    @NotNull
    private String email;

    @NotNull
    private String password;
}
