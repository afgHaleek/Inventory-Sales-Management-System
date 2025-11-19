package com.daoudz.InventoryApplication.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductSalesReportDto(String productName, Integer totalQuantitySold, BigDecimal totalRevenue, List<ProductSalesDetailDto> salesDetails) {
}
