package com.daoudz.InventoryApplication.dto;

import java.math.BigDecimal;

public record TopSoldProductSummaryDto(Long totalQuantitySold, BigDecimal totalPaidRevenue, BigDecimal totalRefundedRevenue, BigDecimal netRevenue) {
}
