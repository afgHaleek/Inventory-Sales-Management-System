package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import com.daoudz.InventoryApplication.repository.inventoryRepo.ProductRepository;
import com.daoudz.InventoryApplication.repository.saleRepo.SaleRepository;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.service.ProductService;
import com.daoudz.InventoryApplication.service.SaleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class DashboardController {

    private final SaleRepository saleRepository;
    private final SaleService saleService;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final ActivityLogService activityLogService;

    @GetMapping("/dashboard")
    public String admin(Model model){
        //sales today
        // From 00:00 to 23:59 today
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        List<Sale>  salesToday =  saleRepository.findSalesBetween(startOfDay, endOfDay);

        BigDecimal totalSalesToday = salesToday.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
//        handled by
        Sale recentSale = saleRepository.findTopByOrderBySaleDateDesc();
        String handledBy = recentSale != null && recentSale.getUser() != null ? recentSale.getUser().getName() : "No Recent Sale";
//       out of stock products
        List<Product> outOfStockProducts = productRepository.findByInventory_Quantity(0);
        int outOfStockCount = outOfStockProducts.size();
//        find draft sale status which needs to be handled
        List<Sale> draftSales = saleRepository.findByStatus(SaleStatus.DRAFT);
        int draftCount = draftSales.size();
//        last 7 days sales
        Map<String, BigDecimal> salesByDay = saleService.findLast7DaysSales();
        List<String> weeklySalesLabels = new ArrayList<>(salesByDay.keySet());
        List<BigDecimal> weeklySalesData = new ArrayList<>(salesByDay.values());

        try {
            model.addAttribute("weeklySalesLabels", new ObjectMapper().writeValueAsString(weeklySalesLabels));
            model.addAttribute("weeklySalesData", new ObjectMapper().writeValueAsString(weeklySalesData));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

//        low stock products
        List<Product> lowestStockProducts = productService.findLowStockProductsCompareToReorderLevel();

//        most recent sales
        List<Sale> recentSales = saleService.findRecentSales(4);

        //recent activities

        model.addAttribute("recentActivities", activityLogService.getRecentActivities());
        model.addAttribute("recentSales", recentSales);
        model.addAttribute("lowestStockProducts", lowestStockProducts);
        model.addAttribute("draftSales", draftSales);
        model.addAttribute("draftCount", draftCount);
        model.addAttribute("outOfStockCount", outOfStockCount);
        model.addAttribute("salesToday", totalSalesToday);
        model.addAttribute("handledBy", handledBy);
        model.addAttribute("page", "/admin/dashboard");
        return "layout/base";
    }


}


