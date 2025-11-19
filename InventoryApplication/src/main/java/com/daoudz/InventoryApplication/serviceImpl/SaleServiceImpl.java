package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.dto.*;
import com.daoudz.InventoryApplication.entity.productAndInventory.Inventory;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.entity.sale.SaleItem;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import com.daoudz.InventoryApplication.repository.saleRepo.SaleItemRepository;
import com.daoudz.InventoryApplication.repository.saleRepo.SaleRepository;
import com.daoudz.InventoryApplication.service.InventoryService;
import com.daoudz.InventoryApplication.service.ProductService;
import com.daoudz.InventoryApplication.service.SaleService;
import com.daoudz.InventoryApplication.service.UserService;
import com.daoudz.InventoryApplication.user_service.PdfInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {
    private final UserService userService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final PdfInvoiceService pdfInvoiceService;
    private final SaleItemRepository saleItemRepository;
    private final SaleRepository saleRepository; // private final SaleRepository saleRepository;

    @Transactional
    public Sale completeSaleAndReturn(SaleForm saleForm, String username) {
        User user = userService.findByEmail(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Sale sale = new Sale();
        sale.setCustomerName(saleForm.getCustomerName());
        sale.setSaleDate(LocalDateTime.now());
        sale.setStatus(saleForm.getSaleStatus());
        sale.setUser(user);

        List<SaleItem> saleItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleItemForm saleItemForm : saleForm.getItems()) {
            Product product = productService.getProductById(saleItemForm.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found."));
            Inventory inventory = product.getInventory();
            int quantity = saleItemForm.getQuantity();
            if (quantity > inventory.getQuantity()) {
                throw new IllegalArgumentException("Not enough inventory for product " + product.getName());
            }

//            update inventory
            inventory.setQuantity(inventory.getQuantity() - quantity);
            inventoryService.saveInventory(inventory);
//            calculate prices
            BigDecimal price = product.getPrice();
            BigDecimal discount = saleItemForm.getDiscount() != null ? BigDecimal.valueOf(saleItemForm.getDiscount()) : BigDecimal.ZERO;
            BigDecimal priceBeforeDiscount = price.multiply(BigDecimal.valueOf(quantity));
            BigDecimal finalPrice = priceBeforeDiscount.subtract(
                    priceBeforeDiscount.multiply(discount).divide(BigDecimal.valueOf(100))
            );

//            create sale item
            SaleItem saleItem = new SaleItem();
            saleItem.setProduct(product);
            saleItem.setQuantity(quantity);
            saleItem.setPrice(price);
            saleItem.setDiscount(discount);
            saleItem.setFinalPrice(finalPrice);
            saleItem.setSale(sale);

            saleItems.add(saleItem);
            totalAmount = totalAmount.add(finalPrice);

        }
        BigDecimal globalDiscount = saleForm.getDiscount() != null ? BigDecimal.valueOf(saleForm.getDiscount()) : BigDecimal.ZERO;
        BigDecimal finalAmountAfterGlobalDiscount = totalAmount.subtract(
                totalAmount.multiply(globalDiscount).divide(BigDecimal.valueOf(100))
        );
        sale.setGlobalDiscount(globalDiscount);
        sale.setSaleItems(saleItems);
        sale.setTotalAmount(finalAmountAfterGlobalDiscount);
       return  saveSale(sale);




    }

    public Sale saveSale(Sale sale) {
       return saleRepository.save(sale);
    }

    @Override
    public Sale getSaleById(Long saleId) {
        return saleRepository.findById(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found."));
    }

    @Override
    public Page<Sale> getAllSales(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("saleDate").descending());
        return saleRepository.findAll(pageable);
    }

    @Override
    public Page<Sale> searchSales(String keyword, SaleStatus status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return saleRepository.searchSales(keyword, status, startDate, endDate, pageable);
    }

    @Transactional
    @Override
    public void cancelSale(Long saleId) {
    Sale sale = getSaleById(saleId);
//    reverse the inventory
        for (SaleItem saleItem : sale.getSaleItems()) {
            Product product = saleItem.getProduct();
            product.getInventory().setQuantity(product.getInventory().getQuantity() + saleItem.getQuantity());
            ProductDto productDto = productService.mapToProductDto(product);
            productService.updateProduct(product.getId(), productDto);
        }

        sale.setStatus(SaleStatus.CANCELLED);
        saleRepository.save(sale);
    }

    @Transactional
    @Override
    public void updateSale(Sale sale) {
        Sale originalSale = getSaleById(sale.getId());

//        restore original inventory
        for (SaleItem saleItem : originalSale.getSaleItems()) {
            Product product = saleItem.getProduct();
            product.getInventory().setQuantity(product.getInventory().getQuantity() + saleItem.getQuantity());
            ProductDto productDto = productService.mapToProductDto(product);
            productService.updateProduct(product.getId(), productDto);
        }

//        validate & apply new sale items
        for (SaleItem newItem : sale.getSaleItems()) {
            Product product = productService.getProductById(newItem.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found."));
            if (newItem.getQuantity() > product.getInventory().getQuantity()) {
                throw new IllegalArgumentException("Not enough inventory for product " + product.getName());
            }

            product.getInventory().setQuantity(product.getInventory().getQuantity() - newItem.getQuantity());
            productService.updateProduct(product.getId(), productService.mapToProductDto(product));

//            update the sale (including sale items)
            originalSale.setCustomerName(sale.getCustomerName());
            originalSale.setSaleDate(sale.getSaleDate());
            originalSale.setStatus(sale.getStatus());
            originalSale.setUser(sale.getUser());
            originalSale.setGlobalDiscount(sale.getGlobalDiscount());
            originalSale.setTotalAmount(sale.getTotalAmount());
            saleRepository.save(originalSale);
        }
    }

    @Override
    public Map<String, BigDecimal> findLast7DaysSales() {
//        prepare last 7days data
        Map<String, BigDecimal> salesByDay = new LinkedHashMap<>();

        List<DayOfWeek> days = List.of(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
        );

        for (DayOfWeek day : days) {
            String label = day.toString().substring(0, 3);
            salesByDay.put(label, BigDecimal.ZERO);
        }



        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
//

//        fetch sales in last 7 days
        LocalDateTime startOfWeek = monday.atStartOfDay();
        LocalDateTime endOfWeek = sunday.atTime(LocalTime.MAX);

        List<Sale> last7DaysSales = saleRepository.findSalesBetween(startOfWeek, endOfWeek);

//        sum sales per day
        for (Sale sale : last7DaysSales) {
            DayOfWeek dayOfWeek = sale.getSaleDate().getDayOfWeek();
            String dayLabel = dayOfWeek.toString().substring(0, 3);
            salesByDay.computeIfPresent(dayLabel, (k ,v) -> v.add(sale.getTotalAmount()));
        }

        return salesByDay;


    }

    public List<Sale> findRecentSales(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return saleRepository.findRecentSales(pageable);
    }

    @Override
    public List<Sale> findTodaySales() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        return saleRepository.findSalesBetween(startOfDay, endOfDay);
    }

    @Override
    public List<Sale> findSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRepository.findSalesBetween(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX));
    }

    @Override
    public ProductSalesReportDto findSalesGroupedByProduct(Long productId) {

        List<Object[]> oResult = saleItemRepository.findSalesDetailsByProductId(productId);
        List<ProductSalesDetailDto> salesByProduct = oResult.stream()
                .map(o -> {
                    String customerName = (String) o[0];
                    LocalDateTime saleDate = (LocalDateTime) o[1];
                    Integer quantity = (Integer) o[2];
                    BigDecimal price = (BigDecimal) o[3];
                    BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
                    String status =  o[4].toString();
                    return new ProductSalesDetailDto(customerName, saleDate, quantity, price, total, status);
                })
                .toList();

        Integer totalQuantity = salesByProduct.stream()
                .mapToInt(ProductSalesDetailDto::quantity)
                .sum();

        BigDecimal totalRevenue = salesByProduct.stream()
                .map(ProductSalesDetailDto::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Product product = productService.getProductById(productId).orElseThrow();



        return new ProductSalesReportDto(
                salesByProduct.isEmpty() ? "" : product.getName(),
                totalQuantity,
                totalRevenue,
                salesByProduct
        );
    }


    @Override
    public List<TopProductSoldDto>  findTopSellingProductsByRevenue() {
        return saleItemRepository.findTopSellingProductsByRevenue();
    }

    public TopSoldProductSummaryDto findTopSoldProductSummary() {
        Long totalQuantity = 0L;
        BigDecimal paidRevenue = BigDecimal.ZERO;
        BigDecimal refundedRevenue = BigDecimal.ZERO;

        List<TopProductSoldDto> topProducts = findTopSellingProductsByRevenue();

        for (TopProductSoldDto dto : topProducts) {
            totalQuantity += dto.totalQuantitySold();

            if (dto.totalRevenue().compareTo(BigDecimal.ZERO) >= 0) {
                paidRevenue = paidRevenue.add(dto.totalRevenue());
            } else {
                refundedRevenue = refundedRevenue.add(dto.totalRevenue());
            }
        }

        BigDecimal netRevenue = paidRevenue.add(refundedRevenue);

        return new TopSoldProductSummaryDto(
                totalQuantity,
                paidRevenue,
                refundedRevenue,
                netRevenue
        );

    }


    @Override
    public ProductSoldByCategory findProductSoldByCategory(Long categoryId) {
        return saleItemRepository.findProductSoldByCategory(categoryId);
    }


    @Override
    public SaleForm convertToSaleForm(Sale sale) {
        SaleForm saleForm = new SaleForm();
        saleForm.setCustomerName(sale.getCustomerName());
        saleForm.setDiscount(sale.getGlobalDiscount() != null ? sale.getGlobalDiscount().doubleValue() : 0.0);
        saleForm.setItems(new ArrayList<>());
        for (SaleItem saleItem : sale.getSaleItems()) {
            SaleItemForm saleItemForm = new SaleItemForm();
            saleItemForm.setProductId(saleItem.getProduct().getId());
            saleItemForm.setQuantity(saleItem.getQuantity());
            saleItemForm.setDiscount(
                    saleItem.getDiscount() != null ? saleItem.getDiscount().doubleValue() : 0.0
            );
            saleForm.getItems().add(saleItemForm);
        }
        return saleForm;
    }


}
