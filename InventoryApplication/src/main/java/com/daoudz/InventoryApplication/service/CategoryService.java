package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.dto.CategoryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> findAll();
    Category findById(Long id);
    Category save(CategoryDto category);
    void deleteById(Long id);
   Optional<Category> getCategoryByName(String name);
   Page<Category> findAllWithPagination(Pageable pageable);
   CategoryDto mapToCategoryDto(Category category);

}
