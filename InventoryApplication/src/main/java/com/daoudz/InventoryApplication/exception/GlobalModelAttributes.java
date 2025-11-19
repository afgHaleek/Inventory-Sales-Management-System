package com.daoudz.InventoryApplication.exception;

import com.daoudz.InventoryApplication.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final ProductService productService;


    @ModelAttribute("archivedProductsCount")
    public Long archivedProductsCount(HttpServletRequest request) {
            String path = request.getRequestURI();
            if (path.startsWith("/products")) {
                return productService.countArchivedProducts();
            }

            return null;
    }

    @ModelAttribute("currentPage")
    public String currentPage(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
