package com.daoudz.InventoryApplication.dto;

import com.daoudz.InventoryApplication.customValidation.ValidationGroups;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@NoArgsConstructor
@Data
public class RegistrationDto {

    private Long id;

    @NotBlank
    @Size(min = 2, message = "Name should be minimum 2 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "please provide valid email")
    private String email;

    @NotBlank(message = "password is required", groups = ValidationGroups.OnCreate.class)
    @Size(min = 6, message = "Password must be minimum 6 characters", groups = ValidationGroups.OnCreate.class)
    private String password;

    @NotBlank(message = "confirm password is required", groups = ValidationGroups.OnCreate.class)
    @Size(min = 6, message = "Password must be minimum 6 characters", groups = ValidationGroups.OnCreate.class)
    private String confirmPassword;


    @NotEmpty(message = "Please select at least one role")
    private List<String> roles;

    private boolean enabled = false;


}
