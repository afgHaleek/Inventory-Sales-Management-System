package com.daoudz.InventoryApplication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AppSettings {

    @Id
    private Long id = 1L;

    private String companyName = "Inventory Application";
    private String companyAddress = "123 Main Street";
    private String companyPhone = "123-456-7890";
    private String companyEmail = "M1oF4@example.com";

    private String currencySymbol = "€";
    private boolean enableStockAlerts = false;

    private String dateFormat = "yyyy-MM-dd";
    private String logoFileName = "logo.png";

    private String footerText = "© 2023 Inventory Application. All rights reserved.";
    private String footerText2 = "Powered by Inventory Application";

}
