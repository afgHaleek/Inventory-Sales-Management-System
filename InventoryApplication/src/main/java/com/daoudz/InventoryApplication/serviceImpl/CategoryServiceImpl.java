package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.dto.CategoryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.exception.DuplicateCategoryException;
import com.daoudz.InventoryApplication.repository.inventoryRepo.ProductRepository;
import com.daoudz.InventoryApplication.repository.saleRepo.CategoryRepository;
import com.daoudz.InventoryApplication.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Page<Category> findAllWithPagination(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Category findById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @Override
    public Category save(CategoryDto categoryDto) {
        Category category = new Category();
        category.setId(categoryDto.getId());
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
//        normalize the name (capitalize first letter  )
        String normalizedName = capitalFirstLetter(category.getName());
//        check if we are updating or creating
        if (category.getId() == null) {
//            creating new prevent duplicates
            if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
                throw new DuplicateCategoryException("Category with this name already exists");
            }
        } else {
            Optional<Category> existingCategory = categoryRepository.findByNameIgnoreCase(category.getName());
            if (existingCategory.isPresent() && !existingCategory.get().getId().equals(category.getId())) {
                throw new DuplicateCategoryException("Another Category with this name already exists");
            }
        }

        category.setName(normalizedName);
        return categoryRepository.save(category);

    }



    @Override
    public void deleteById(Long id) {
//        check if the category has any products
        long productCount = productRepository.countByCategoryId(id);
        if (productCount > 0) {
            throw new IllegalStateException("Category has associated products and cannot be deleted");
        }

        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        categoryRepository.delete(category);
    }

    @Override
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    private String capitalFirstLetter(String name) {
            if (name == null || name.isBlank()) return name;
            return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    @Override
    public CategoryDto mapToCategoryDto(Category category){
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setId(category.getId());
        categoryDto.setName(category.getName());
        categoryDto.setDescription(category.getDescription());
        return categoryDto;
    }

}
