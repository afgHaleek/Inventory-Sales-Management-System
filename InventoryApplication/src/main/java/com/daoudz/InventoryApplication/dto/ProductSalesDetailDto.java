package com.daoudz.InventoryApplication.dto;

import com.daoudz.InventoryApplication.enums.SaleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductSalesDetailDto(String customerName, LocalDateTime saleDate, Integer quantity, BigDecimal price, BigDecimal total, String status) {
}
