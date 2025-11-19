package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.SaleForm;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.entity.sale.SaleItem;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.service.ProductService;
import com.daoudz.InventoryApplication.service.SaleService;
import com.daoudz.InventoryApplication.user_service.PdfInvoiceService;
import com.daoudz.InventoryApplication.utilities.HashIdEncoder;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/sale")
@RequiredArgsConstructor
public class SaleController {

    private final ProductService productService;
    private final SaleService saleService;
    private final PdfInvoiceService pdfInvoiceService;
    private final ActivityLogService activityLogService;
    private final HashIdEncoder hashIdEncoder;



    @GetMapping("/list")
    public String listSales(@RequestParam(value = "keyword", defaultValue = "", required = false) String keyword, @RequestParam(value = "status", defaultValue = "", required = false) String status, @RequestParam(value = "saleDate", defaultValue = "", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate saleDate, @RequestParam(value = "sort", defaultValue = "", required = false) String sort, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "9") int size, Model model) {
        Pageable pageable;
        size = 9;
//        sorting logic
        switch (sort != null ? sort : "") {
            case "amountDesc" -> pageable = PageRequest.of(page, size, Sort.by("totalAmount").descending());
            case "amountAsc" -> pageable = PageRequest.of(page, size, Sort.by("totalAmount").ascending());
            case "newest" -> pageable = PageRequest.of(page, size, Sort.by("saleDate").descending());
            case "oldest" -> pageable = PageRequest.of(page, size, Sort.by("saleDate").ascending());
            default -> pageable = PageRequest.of(page, size);
        }

        SaleStatus saleStatus = null;

        if (status != null && !status.isEmpty()) {
            try {
                saleStatus = SaleStatus.valueOf(status);
            } catch (IllegalArgumentException e) {
                status = null;
            }
        }

        LocalDateTime startDate;
        LocalDateTime endDate;

        if (saleDate != null) {
            startDate = saleDate.atStartOfDay();
            endDate = saleDate.plusDays(1).atStartOfDay(); // exclusive end
        } else {
            startDate = LocalDateTime.of(2000, 1, 1, 0, 0); // Safe lower bound
            endDate = LocalDateTime.of(2100, 1, 1, 0, 0); // Safe upper bound
        }



        boolean isFiltered = keyword != null || status != null || saleDate != null || sort != null;
        Page<Sale> sales = isFiltered ? saleService.searchSales(keyword, saleStatus, startDate, endDate, pageable) : saleService.getAllSales(pageable.getPageNumber(), pageable.getPageSize());

        // If requested page is beyond total pages, reset to last page
        if (pageable.getPageNumber() >= sales.getTotalPages() && sales.getTotalPages() > 0) {
            int lastPage = sales.getTotalPages() - 1;
            pageable = PageRequest.of(lastPage, pageable.getPageSize());
            sales = isFiltered ? saleService.searchSales(keyword, saleStatus, startDate, endDate, pageable) : saleService.getAllSales(pageable.getPageNumber(), pageable.getPageSize());
        }

        model.addAttribute("sales", sales);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("saleDate", saleDate);
        model.addAttribute("sort", sort);
        model.addAttribute("page", "sale/sale-list");
        return "layout/base";
    }



    @GetMapping("/new")
    public String showSaleForm(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("saleForm", new SaleForm());
        model.addAttribute("saleStatuses", List.of(SaleStatus.PAID, SaleStatus.DRAFT));
        model.addAttribute("page", "sale/sale-form");
        return "layout/base";
    }

    @PostMapping("/save")
    public String saveSale(@Valid @ModelAttribute("saleForm") SaleForm saleForm, BindingResult result, Model model, Principal principal, RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "redirect:/sale/new";
        }

        Sale sale =  saleService.completeSaleAndReturn(saleForm, principal.getName());
        activityLogService.log( "New Sale has made to " +  sale.getCustomerName(), sale.getUser());
        redirectAttributes.addFlashAttribute("success", "Sale saved successfully!");
//        redirect to open invoice
        return "redirect:/sale/invoice/" + hashIdEncoder.encode(sale.getId());

    }

    @GetMapping("/cancel/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String cancelSale(@PathVariable String encodedId, RedirectAttributes redirectAttributes) {

        Long id = hashIdEncoder.decode(encodedId);
        saleService.cancelSale(id);
        Sale sale = saleService.getSaleById(id);
        activityLogService.log( "Sale has been cancelled #" + sale.getId() , sale.getUser());
        redirectAttributes.addFlashAttribute("success", "Sale cancelled successfully!");
        return "redirect:/sale/list";
    }

    @GetMapping("/pay/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String markSaleAsPaid(@PathVariable String encodedId, RedirectAttributes redirectAttributes) {
        Long id = hashIdEncoder.decode(encodedId);
        Sale sale = saleService.getSaleById(id);
        if (sale.getStatus() == SaleStatus.DRAFT) {
            sale.setStatus(SaleStatus.PAID);
            saleService.saveSale(sale);
            activityLogService.log( "Sale has been marked as paid #" + sale.getId() , sale.getUser());
        }
        redirectAttributes.addFlashAttribute("success", "Sale marked as paid successfully!");
        return "redirect:/sale/list";
    }

    @GetMapping("/refund/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String refundSale(@PathVariable String encodedId, RedirectAttributes redirectAttributes) {
        Long id = hashIdEncoder.decode(encodedId);
        Sale sale = saleService.getSaleById(id);
        if (sale.getStatus() == SaleStatus.PAID) {
            sale.setStatus(SaleStatus.REFUNDED);
            saleService.saveSale(sale);

            for (SaleItem saleItem : sale.getSaleItems()) {
                Product product = saleItem.getProduct();
                product.getInventory().setQuantity(product.getInventory().getQuantity() + saleItem.getQuantity());
                productService.saveProduct(product);
            }
        }

        activityLogService.log( "Sale has been refunded #" + sale.getId() , sale.getUser());
        redirectAttributes.addFlashAttribute("success", "Sale refunded successfully!");
        return "redirect:/sale/list";
    }


    @GetMapping("/invoice/{encodedId}")
    public void viewInvoice(@PathVariable String encodedId, HttpServletResponse response){

        Long id = hashIdEncoder.decode(encodedId);
        try {
            Sale sale = saleService.getSaleById(id);
            response.setContentType("application/pdf");
            response.setHeader("content-disposition", "inline; filename=invoice.pdf");
            pdfInvoiceService.generatePdfInvoice(sale, response.getOutputStream());
            activityLogService.log(  "#INV" + sale.getId() + " Invoice has been generated " , sale.getUser());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
