package com.daoudz.InventoryApplication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryDto {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, message = "Name should be minimum 2 characters")
    private String name;
    @NotBlank(message = "Description is required")
    @Size(min = 10, message = "Description should be less than 10 characters")
    private String description;

}
