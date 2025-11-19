package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.ProductDto;
import com.daoudz.InventoryApplication.dto.ProductListDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.entity.productAndInventory.ProductView;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.inventoryRepo.ProductViewRepository;
import com.daoudz.InventoryApplication.repository.saleRepo.SaleItemRepository;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.service.CategoryService;
import com.daoudz.InventoryApplication.service.ProductService;
import com.daoudz.InventoryApplication.service.UserService;
import com.daoudz.InventoryApplication.serviceImpl.CategoryServiceImpl;
import com.daoudz.InventoryApplication.serviceImpl.ProductServiceImpl;
import com.daoudz.InventoryApplication.utilities.HashIdEncoder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryServiceImpl categoryService;
    private final UserService userService;
    private final ActivityLogService activityLogService;
    private final HashIdEncoder hashIdEncoder;
    private final SaleItemRepository saleItemRepository;
    private final ProductViewRepository productViewRepository;


//    helper method for product listing
private String handleProductListing(boolean archived,
                                    Model model,
                                    int page,
                                    int size,
                                    String keyword,
                                    String category,
                                    String stockStatus,
                                    String sort) {
    boolean isFiltered = keyword != null || category != null || stockStatus != null || sort != null;
    size = 8;
    Pageable pageable = PageRequest.of(page, size);

    Page<Product> productPage = archived
            ? (isFiltered ? productService.searchAndFilterArchived(keyword, category, stockStatus, pageable, sort)
            : productService.findAllArchivedWithPagination(pageable))
            : (isFiltered ? productService.searchAndFilter(keyword, category, stockStatus, pageable, sort)
            : productService.findAllWithPagination(pageable));

    // Reset to last page if requested page is out of bounds
    if (pageable.getPageNumber() >= productPage.getTotalPages() && productPage.getTotalPages() > 0) {
        int lastPage = productPage.getTotalPages() - 1;
        pageable = PageRequest.of(lastPage, pageable.getPageSize());
        productPage = archived
                ? (isFiltered ? productService.searchAndFilterArchived(keyword, category, stockStatus, pageable, sort)
                : productService.findAllArchivedWithPagination(pageable))
                : (isFiltered ? productService.searchAndFilter(keyword, category, stockStatus, pageable, sort)
                : productService.findAllWithPagination(pageable));
    }

    Page<ProductDto> productDtoPage = productPage.map(productService::mapToProductDto);

    model.addAttribute("productPage", productDtoPage);
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("selectedCategory", category);
    model.addAttribute("selectedStock", stockStatus);
    model.addAttribute("selectedSort", sort);
    model.addAttribute("archivedCount", productService.countArchivedProducts());
    model.addAttribute("keyword", keyword == null ? "" : keyword);
    model.addAttribute("page", archived ? "product/archived-list" : "product/list");

    return "layout/base";
}

//end of helper method




    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public String getAllProducts(Model model, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "8") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String category, @RequestParam(required = false) String stockStatus, @RequestParam(required = false) String sort) {
        return handleProductListing(false, model, page, size, keyword, category, stockStatus, sort);
    }


    @GetMapping("/archived")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String getAllArchivedProducts(Model model, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "8") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) String category, @RequestParam(required = false) String stockStatus, @RequestParam(required = false) String sort ) {
      return handleProductListing(true, model, page, size, keyword, category, stockStatus, sort);
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String newProduct(Model model, HttpServletRequest request) {


        if (!model.containsAttribute("productDto")) {
            model.addAttribute("productDto", new ProductDto());
        }

        if (!model.containsAttribute("categories")) {
            model.addAttribute("categories", categoryService.findAll());
        }

        model.addAttribute("page", "/product/product-form");
        return "layout/base";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String saveProduct(@AuthenticationPrincipal CustomUserDetails userDetails, @Valid @ModelAttribute("productDto") ProductDto productDto, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        boolean isCreating = productDto.getId() == null;

        if (isCreating && (productDto.getImage() == null || productDto.getImage().isEmpty())) {
            result.rejectValue("image", "productDto.image", "Please select an image file.");
        }

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.productDto", result);
            redirectAttributes.addFlashAttribute("productDto", productDto);
            redirectAttributes.addFlashAttribute("categories", categoryService.findAll());
            return "redirect:/products/new";
        }


        if (isCreating ) {
            productService.createProduct(productDto);
            activityLogService.log("New Product " + productDto.getName() + " has added", userDetails.getUser());
        } else {
            productService.updateProduct(productDto.getId(), productDto);
            activityLogService.log("Product " + productDto.getName() + " has updated", userDetails.getUser());

        }
        return "redirect:/products";
    }

    @GetMapping("/edit/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String editProduct(@PathVariable String encodedId, Model model) {
        Long id = hashIdEncoder.decode(encodedId);
        Product product = productService.getProductById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        ProductDto productDto = productService.mapToProductDto(product);
        model.addAttribute("productDto", productDto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("page", "/product/product-form");
        return "layout/base";
    }

    @GetMapping("/delete/{encodedId}")
    public String deleteProduct(@PathVariable String encodedId) {
        Long id = hashIdEncoder.decode(encodedId);
        productService.deleteProduct(id);
        return "redirect:/products";
    }

    @GetMapping("/archive/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String archiveProduct(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable String encodedId) {
        Long id = hashIdEncoder.decode(encodedId);
        productService.archiveProduct(id);
        String productName = productService.getProductById(id).get().getName();
        activityLogService.log("Product " + productName + " has archived", userDetails.getUser());
        return "redirect:/products";
    }

    @GetMapping("/unarchive/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String unarchiveProduct(@AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable String encodedId) {
        Long id = hashIdEncoder.decode(encodedId);
        productService.unarchiveProduct(id);
        productService.archiveProduct(id);
        String productName = productService.getProductById(id).get().getName();
        activityLogService.log("Product " + productName + " has unarchived", userDetails.getUser());
        return "redirect:/products/archived";
    }

    @GetMapping("/view/{encodedId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_STAFF')")
    public String viewProduct(@PathVariable String encodedId, Model model, HttpSession session, @AuthenticationPrincipal CustomUserDetails currentUser) {
        Long id = hashIdEncoder.decode(encodedId);
        Product product = productService.viewProduct(id);

        String sessionKey = "viewed_product_" + id;
        Long lastViewTime = (Long) session.getAttribute(sessionKey);

        long now = System.currentTimeMillis();
        long coolDown = 30 * 60 * 1000; // 30 minutes in milliseconds

        if (lastViewTime == null || (now - lastViewTime) > coolDown) {
            //record the view
            ProductView view = new ProductView();
            view.setProduct(product);

            if (currentUser != null) {
                view.setUser(currentUser.getUser());
            }

            productViewRepository.save(view);
            session.setAttribute(sessionKey, now); // store last view time in session

        }


        long totalSold = saleItemRepository.getTotalSoldByProductId(id);
        long totalViews = productViewRepository.countByProductId(id);

        ProductDto productDto = productService.mapToProductDto(product);
        model.addAttribute("productDto", productDto);
        model.addAttribute("totalSold", totalSold);
        model.addAttribute("totalViews", totalViews);
        model.addAttribute("page", "/product/product-view");
        return "layout/base";
    }

    @GetMapping("/all")
    @ResponseBody
    public ResponseEntity<List<ProductListDto>> fetchAllProducts() {

    try {
        List<ProductListDto> products =
                productService.getAllProducts()
                        .stream()
                        .map(p -> new ProductListDto(p.getId(), p.getName()))
                        .toList();

        if (products.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(products);
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    }









}
