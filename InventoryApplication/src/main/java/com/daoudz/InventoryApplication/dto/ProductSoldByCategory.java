package com.daoudz.InventoryApplication.dto;

import java.math.BigDecimal;

public record ProductSoldByCategory(Long totalQuantity, BigDecimal totalRevenue, String categoryName) {
}
