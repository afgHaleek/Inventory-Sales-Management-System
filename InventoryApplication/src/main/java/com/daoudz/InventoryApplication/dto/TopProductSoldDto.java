package com.daoudz.InventoryApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;



public record TopProductSoldDto(
    String productName,
    Long totalQuantitySold,
    BigDecimal totalRevenue) {}
