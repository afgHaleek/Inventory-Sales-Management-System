package com.daoudz.InventoryApplication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordResetDto {
    @NotBlank
    private String token;

    @NotBlank
    @Size(min = 6, message = "Password must be minimum 6 characters")
    private String password;

    @NotBlank
    String confirmPassword;
}
