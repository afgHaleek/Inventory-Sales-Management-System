package com.daoudz.InventoryApplication.dto;

import com.daoudz.InventoryApplication.customValidation.ValidImage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDto {

    Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, message = "Name should be minimum 2 characters")
    private String name;

    @Size(max = 500, message = "Description should be less than 500 characters")
    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price should be greater than or equal to 0.01")
    private BigDecimal price;

    @ValidImage
    private MultipartFile image;

    private String imageUrl;

    @NotBlank(message = "Unit is required")
    private String unit;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "1", message = "Quantity should be greater than or equal to 1")
    private int quantity;

    @NotNull(message = "Reorder Level is required")
    @DecimalMin(value = "4", message = "Reorder Level should be greater than or equal to 4")
    private int reorderLevel;


    private boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @NotBlank(message = "Category is required")
    private String categoryName; // This can be category name or category ID as string


}


