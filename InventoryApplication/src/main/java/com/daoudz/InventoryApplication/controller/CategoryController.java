package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.CategoryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.exception.DuplicateCategoryException;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.service.CategoryService;
import com.daoudz.InventoryApplication.serviceImpl.CategoryServiceImpl;
import com.daoudz.InventoryApplication.utilities.HashIdEncoder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ActivityLogService activityLogService;
    private final HashIdEncoder hashIdEncoder;


    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String listCategories(Model model, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "6") int size) {

        if (!model.containsAttribute("categoryDto")) {
            model.addAttribute("categoryDto", new CategoryDto());
        }

        Page<Category> categoryPage = categoryService.findAllWithPagination(PageRequest.of(page, size));
       Page<CategoryDto> categoryDtoPage = categoryPage.map(categoryService::mapToCategoryDto);
        model.addAttribute("categoryPage", categoryDtoPage);
        model.addAttribute("page", "/category/list");
        return "layout/base";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String saveCategory(@AuthenticationPrincipal CustomUserDetails userDetails, @Valid @ModelAttribute("categoryDto") CategoryDto categoryDto, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoryDto", result);
            redirectAttributes.addFlashAttribute("categoryDto", categoryDto);
            return "redirect:/admin/categories";
        }

        try {
            categoryService.save(categoryDto);
            activityLogService.log("New Category" + categoryDto.getName() + " has added", userDetails.getUser());
        } catch (DuplicateCategoryException ex) {
//            adding validation error to the name field
            result.rejectValue("name", "categoryDto.name", ex.getMessage());
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoryDto", result);
            redirectAttributes.addFlashAttribute("categoryDto", categoryDto);
            return "redirect:/admin/categories";
        }

        return "redirect:/admin/categories";
    }

    @GetMapping("/edit/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String editCategory(@PathVariable("encodedId") String encodedId, Model model, RedirectAttributes redirectAttributes) {
        Long id = hashIdEncoder.decode(encodedId);
        Category category = categoryService.findById(id);
        CategoryDto categoryDto = categoryService.mapToCategoryDto(category);
        redirectAttributes.addFlashAttribute("categoryDto", categoryDto);
        return "redirect:/admin/categories";
    }

    @GetMapping("/delete/{encodedId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String deleteCategory(@PathVariable("encodedId") String encodedId, RedirectAttributes redirectAttributes) {
        Long id = hashIdEncoder.decode(encodedId);
        try {
            categoryService.deleteById(id);

        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }


    @GetMapping("/all")
    @ResponseBody
    public ResponseEntity<List<CategoryDto>> findAllCategories() {

        try {
            List<CategoryDto> categoryDtos = categoryService.findAll().stream()
                    .map(categoryService::mapToCategoryDto)
                    .toList();

            if (categoryDtos.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(categoryDtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


}
