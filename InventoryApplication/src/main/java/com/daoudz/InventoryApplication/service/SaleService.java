package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.dto.*;
import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SaleService {
    public Sale completeSaleAndReturn(SaleForm saleForm, String username);
    Sale saveSale(Sale sale);
    Sale getSaleById(Long id);
    Page<Sale> getAllSales(int page, int size);
    void cancelSale(Long id);
    void updateSale(Sale sale);
    SaleForm convertToSaleForm(Sale sale);

    Map<String, BigDecimal> findLast7DaysSales();
    List<Sale> findRecentSales(int limit);
    Page<Sale> searchSales(String keyword, SaleStatus status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<Sale> findTodaySales();
    List<Sale> findSalesByDateRange(LocalDate startDate, LocalDate endDate);
    ProductSalesReportDto findSalesGroupedByProduct(Long productId);
    List<TopProductSoldDto> findTopSellingProductsByRevenue();
    TopSoldProductSummaryDto findTopSoldProductSummary();
    ProductSoldByCategory findProductSoldByCategory(Long categoryId);

}
