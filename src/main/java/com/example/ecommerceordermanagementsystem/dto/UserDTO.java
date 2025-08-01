package com.example.ecommerceordermanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class UserDTO {

    private String email;

    @NotBlank(message = "Customer name is required")
    private String customerName;


    private String password;

    private String prePassword;
}
