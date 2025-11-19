package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.*;
import com.daoudz.InventoryApplication.entity.AppSettings;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.service.CategoryService;
import com.daoudz.InventoryApplication.service.ProductService;
import com.daoudz.InventoryApplication.service.SaleService;
import com.daoudz.InventoryApplication.serviceImpl.AppSettingsService;
import com.daoudz.InventoryApplication.user_service.PdfReportGenerator;
import com.daoudz.InventoryApplication.utilities.HashIdEncoder;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Controller
@RequestMapping("/admin/reports")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@RequiredArgsConstructor
public class ReportsController {

    private final ProductService productService;
    private final PdfReportGenerator pdfReportGenerator;
    private final ActivityLogService activityLogService;
    private final CategoryService categoryService;
    private final SaleService saleService;
    private final HashIdEncoder hashIdEncoder;
    private final AppSettingsService appSettingsService;
    @Value("${app.upload.dir}")
    private String uploadDir;


    @GetMapping
    public String reports(Model model) {
        model.addAttribute("page", "reports/reports");
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("products", productService.getAllProducts());
        return "layout/base";
    }

    @GetMapping("/low-stock")
    public String generateLowStockProductsReport(@AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        AppSettings settings = appSettingsService.getSettings();
        AtomicInteger counter = new AtomicInteger(1);


        try {
            List<Product> lowStockProducts =
                    productService.findLowStockProductsCompareToReorderLevel();
            if (lowStockProducts.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "No low stock products found.");
                return "redirect:/admin/reports";
            }

            response.setContentType("application/pdf");
            response.setHeader("content-disposition", "inline; filename=low_stock_products.pdf");
            List<List<String>> data = lowStockProducts
                    .stream()
                    .map(p -> List.of(
                            String.valueOf(counter.getAndIncrement()),
                            p.getName(),
                            p.getCategory().getName(),
                            String.valueOf(p.getInventory().getQuantity()),
                            String.valueOf(p.getReorderLevel())
                    ))
                    .toList();


            String[] headers = {"ID", "Product Name", "Category", "Quantity", "Reorder Level"};
            String reportTitle = settings.getCompanyName() +  "\nLow Stock Products Report";
            String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
            String logoAddress = uploadDir + "/" + settings.getLogoFileName();
            pdfReportGenerator.generateReport(reportTitle, headers, data, response.getOutputStream(), footer, null, logoAddress);
            activityLogService.log("Low Stock Products Report has been generated", userDetails.getUser());

        return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }




        @GetMapping("/out-of-stock")
        public String generateOutOfStockProductsReport (@AuthenticationPrincipal CustomUserDetails
        userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes){
            AppSettings settings = appSettingsService.getSettings();
            AtomicInteger counter = new AtomicInteger(1);

            try {
                List<Product> outOfStockProducts =
                        productService.findOutOfStockProducts();
                if (outOfStockProducts.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No out of stock products found.");
                    return "redirect:/admin/reports";
                }
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=out_of_stock_products.pdf");
                List<List<String>> resultsOfOutOfStockProducts =
                        outOfStockProducts
                                .stream()
                                .map(p -> List.of(
                                        String.valueOf(counter.getAndIncrement()),
                                        p.getName(),
                                        p.getCategory().getName(),
                                        String.valueOf(p.getInventory().getQuantity())
                                ))
                                .toList();

                String[] headers = { "ID", "Product Name", "Category", "Quantity"};
                String reportTitle = settings.getCompanyName() + "\nOut of Stock Products Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                pdfReportGenerator.generateReport(reportTitle, headers, resultsOfOutOfStockProducts, response.getOutputStream(), footer, null, logoAddress);
                activityLogService.log("Out of Stock Products Report has been generated", userDetails.getUser());
            return null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }

        @GetMapping("/inventory-summary")
        public String getProductInventorySummary(@AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
                AppSettings settings = appSettingsService.getSettings();
                AtomicInteger counter = new AtomicInteger(1);

            try {
                List<ProductInventorySummaryDto> productInventorySummary =
                        productService.findProductInventorySummary();
                if (productInventorySummary.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No product inventory summary found.");
                    return "redirect:/admin/reports";
                }
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=product_inventory_summary.pdf");
                List<List<String>> productInventorySummaryResult =
                        productInventorySummary
                                .stream()
                                .map(p -> List.of(
                                        String.valueOf(counter.getAndIncrement()),
                                        p.productName(),
                                        String.valueOf(p.quantity())
                                ))
                                .toList();

                String[] headers = {"ID", "Product Name", "Quantity"};
                String reportTitle = settings.getCompanyName() + "\nProduct Inventory Summary Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                pdfReportGenerator.generateReport(reportTitle, headers, productInventorySummaryResult, response.getOutputStream(), footer, null, logoAddress);
                activityLogService.log("Product Inventory Summary Report has been generated", userDetails.getUser());
            return null;
            } catch (Exception e) {
                throw new RuntimeException(e);

            }
        }

        @GetMapping("/products-by-category")
        public String generateNumOfProductsPerCategoryReport(@AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
                    AppSettings settings = appSettingsService.getSettings();
                    AtomicInteger counter = new AtomicInteger(1);

            try {
                List<ProductCategoryDto> productCategoryDtos =
                        productService.findProductCategorySummary();
                if (productCategoryDtos.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No Product Found in Categories.");
                    return "redirect:/admin/reports";
                }

                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=num_of_products_per_category.pdf");
                List<List<String>> productCategoryDtosResult =
                        productCategoryDtos
                                .stream()
                                .map(p -> List.of(
                                        String.valueOf(counter.getAndIncrement()),
                                        p.categoryName(),
                                        String.valueOf(p.numOfProductsInCategory())
                                ))
                                .toList();

                String[] headers = {"ID", "Category Name", "Number of Products"};
                String reportTitle = settings.getCompanyName() + "\nNumber of Products per Category Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                pdfReportGenerator.generateReport(reportTitle, headers, productCategoryDtosResult, response.getOutputStream(), footer, null, logoAddress);
                activityLogService.log("Number of Products per Category Report has been generated", userDetails.getUser());
            return null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @GetMapping("/sales/daily")
       public String getTodaySales(@AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
            List<Sale> todaySales = saleService.findTodaySales();
            AppSettings settings = appSettingsService.getSettings();
            AtomicInteger counter = new AtomicInteger(1);


            if (todaySales.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "No sales found for today.");
                return "redirect:/admin/reports";
            }

            try {
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=today_sales.pdf");

                BigDecimal total = todaySales.stream()
                        .map(Sale::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);



                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss");
                List<List<String>> rowData = todaySales.stream()
                        .map(s -> List.of(
                                String.valueOf(counter.getAndIncrement()),
                                s.getCustomerName(),
                                s.getStatus().name(),
                                s.getSaleDate().format(formatter),
                                s.getTotalAmount().toString()
                        ))
                        .toList();
                String[] headers = {"ID", "Customer Name", "Status", "Sale Date", "Total Amount"};
                String reportTitle =settings.getCompanyName() + "\nToday's Sales Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                String totalSalesFooter = "Total Sales: " + settings.getCurrencySymbol() + total;

                pdfReportGenerator.generateReport(reportTitle, headers, rowData, response.getOutputStream(), totalSalesFooter, footer, logoAddress);
                activityLogService.log("Today's Sales Report has been generated", userDetails.getUser());
                return null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }


        @GetMapping("/sales-by-date-range")
       public String generateSalesByDateRangeReport(
               @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
               @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
               @AuthenticationPrincipal CustomUserDetails userDetails,
               HttpServletResponse response,
               RedirectAttributes redirectAttributes) {

            AppSettings settings = appSettingsService.getSettings();
            AtomicInteger counter = new AtomicInteger(1);



            if (startDate == null || endDate == null) {
                redirectAttributes.addFlashAttribute("error", "Date range is required.");
                return "redirect:/admin/reports";
            }

            LocalDate today = LocalDate.now();

            if (startDate.isAfter(today) || endDate.isAfter(today)) {
                redirectAttributes.addFlashAttribute("error", "Date range cannot be in the future.");
                return "redirect:/admin/reports";
            }

               if (startDate.isAfter(endDate)) {
                   redirectAttributes.addFlashAttribute("error", "Start date cannot be after end date.");
                   return "redirect:/admin/reports";
               }



            try {
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=sales_by_date_range.pdf");
                List<Sale> salesByDateRange = saleService.findSalesByDateRange(startDate, endDate);

                if (salesByDateRange.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No sales found for the specified date range.");
                    return "redirect:/admin/reports";
                }

                BigDecimal total = salesByDateRange.stream()
                        .map(Sale::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss");

                List<List<String>> rowData = salesByDateRange.stream()
                        .map(s -> List.of(
                                String.valueOf(counter.getAndIncrement()),
                                s.getCustomerName(),
                                s.getStatus().name(),
                                s.getSaleDate().format(formatter),
                                s.getTotalAmount().toString()
                        ))
                        .toList();

                String[] headers = {"ID", "Customer Name", "Status", "Sale Date", "Total Amount"};
                String reportTitle = settings.getCompanyName() + "\nSales by Date Range Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                String totalSales = "Total Sales: " + settings.getCurrencySymbol() + total;
                pdfReportGenerator.generateReport(reportTitle, headers, rowData, response.getOutputStream(), totalSales, footer, logoAddress);
                activityLogService.log("Sales by Date Range Report has been generated", userDetails.getUser());
                return null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }


        @GetMapping("/sales/by-product/{encodedId}")
        public String getSalesByProduct(@PathVariable("encodedId") String  encodedId, @AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
                Long productId = hashIdEncoder.decode(encodedId);
                AppSettings settings = appSettingsService.getSettings();
                AtomicInteger counter = new AtomicInteger(1);

                if (productId == null) {
                    redirectAttributes.addFlashAttribute("error", "Product ID is required.");
                    return "redirect:/admin/reports";
                }

            try {
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=sales_by_product.pdf");

                ProductSalesReportDto salesByProduct = saleService.findSalesGroupedByProduct(productId);

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                List<List<String>> rowData = salesByProduct.salesDetails().stream()
                        .map(s -> List.of(
                                s.customerName(),
                                s.saleDate().format(formatter),
                                String.valueOf(s.quantity()),
                                s.total().toString(),
                                s.status()
                        ))
                        .toList();

                if (salesByProduct.salesDetails().isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No sales found for the specified product.");
                    return "redirect:/admin/reports";
                }

                String[] headers = {"Customer Name", "Sale Date", "Quantity", "Total Amount", "Status"};
                String extraFooter = "Total Sold: " + salesByProduct.totalQuantitySold() + "\nTotal Revenue: " + settings.getCurrencySymbol() + salesByProduct.totalRevenue();
                String reportTitle = settings.getCompanyName() + "\nSales by Product Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                pdfReportGenerator.generateReport(reportTitle, headers, rowData, response.getOutputStream(), footer, extraFooter, logoAddress);
                activityLogService.log("Sales by Product Report has been generated", userDetails.getUser());
                return null;

            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }


        @GetMapping("/sales/top-products")
        public String getTopSoldProducts(@AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
            AppSettings settings = appSettingsService.getSettings();
            AtomicInteger counter = new AtomicInteger(1);

            try {
                response.setContentType("application/pdf");
                response.setHeader("content-disposition", "inline; filename=top_sold_products.pdf");

                List<TopProductSoldDto> topSoldProducts = saleService.findTopSellingProductsByRevenue();
                TopSoldProductSummaryDto topSoldProductsSummary = saleService.findTopSoldProductSummary();

                if (topSoldProducts.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "No top selling products found.");
                    return "redirect:/admin/reports";
                }

                List<List<String>> rowData = topSoldProducts.stream()
                        .map(p -> List.of(
                                String.valueOf(counter.getAndIncrement()),
                                p.productName(),
                                String.valueOf(p.totalQuantitySold()),
                                String.valueOf(p.totalRevenue())
                        ))
                        .toList();

                String[] headers = {"ID", "Product Name", "Total Quantity Sold", "Total Revenue"};
                String reportTitle = settings.getCompanyName() + "\nTop Selling Products Report";
                String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                String extraField = "\nTotal Quantity Sold: " + topSoldProductsSummary.totalQuantitySold() + "\nTotal Revenue from PAID Sales: " + settings.getCurrencySymbol() + topSoldProductsSummary.totalPaidRevenue() + "\nTotal Refunded Revenue: €" + topSoldProductsSummary.totalRefundedRevenue() + "\nNet Revenue: €" + topSoldProductsSummary.netRevenue();
                pdfReportGenerator.generateReport(reportTitle, headers, rowData, response.getOutputStream(), footer, extraField, logoAddress);
                activityLogService.log("Top Selling Products Report has been generated", userDetails.getUser());
                return null;

            } catch (Exception e) {
                throw new RuntimeException(e);

            }
        }


        @GetMapping("/sales/by-category/{encodedId}")
        public String getSalesByCategory(@PathVariable("encodedId") String encodedId, @AuthenticationPrincipal CustomUserDetails userDetails, HttpServletResponse response, RedirectAttributes redirectAttributes) {
                    Long categoryId = hashIdEncoder.decode(encodedId);
                    AppSettings settings = appSettingsService.getSettings();
                    AtomicInteger counter = new AtomicInteger(1);


                    if (categoryId == null) {
                        redirectAttributes.addFlashAttribute("error", "Category ID is required.");
                        return "redirect:/admin/reports";
                    }

              try {
                  response.setContentType("application/pdf");
                  response.setHeader("content-disposition", "inline; filename=sales_by_category.pdf");

                  ProductSoldByCategory productSoldByCategory = saleService.findProductSoldByCategory(categoryId);

                  if (productSoldByCategory == null) {
                      redirectAttributes.addFlashAttribute("error", "No sales found for the specified category.");
                      return "redirect:/admin/reports";
                  }

                  List<List<String>> rowData = List.of(
                          List.of(
                                  String.valueOf(counter.getAndIncrement()),
                                  productSoldByCategory.categoryName(),
                                  String.valueOf(productSoldByCategory.totalQuantity()),
                                  String.valueOf(productSoldByCategory.totalRevenue())
                          )
                  );

                  String[] headers = {"ID", "Category Name", "Total Quantity Sold", "Total Revenue"};
                  String reportTitle = settings.getCompanyName() + "\nSales by Category Report";
                  String footer = settings.getCompanyName() + "\n" + settings.getCompanyAddress() + "\n" + settings.getCompanyPhone();
                  String logoAddress = uploadDir + "/" + settings.getLogoFileName();
                  pdfReportGenerator.generateReport(reportTitle, headers, rowData, response.getOutputStream(), footer, null, logoAddress);
                  activityLogService.log("Sales by Category Report has been generated", userDetails.getUser());
                  return null;


              } catch (Exception e) {
                  throw new RuntimeException(e);
              }
        }




}
