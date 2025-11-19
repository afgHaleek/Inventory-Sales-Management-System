package com.daoudz.InventoryApplication.dto;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class SettingsDto {

    @NotBlank
    @Size(min = 2, message = "Name should be minimum 2 characters")
    private String companyName;

    @NotBlank
    private String companyAddress;

    @NotBlank
    @Digits(integer = 10, fraction = 0, message = "Phone number must be 10 digits")
    private String companyPhone;

    @NotBlank
    @Email
    private String companyEmail;

    @NotBlank
    private String currencySymbol;
    private boolean enableStockAlerts;

    @NotBlank
    private String dateFormat;

    private MultipartFile logoFileName;

    @NotBlank
    private String footerText;
    @NotBlank
    private String footerText2;
}
