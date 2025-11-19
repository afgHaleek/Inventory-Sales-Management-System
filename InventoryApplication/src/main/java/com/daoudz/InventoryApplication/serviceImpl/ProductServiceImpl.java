package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.config.FileStorageProperties;
import com.daoudz.InventoryApplication.dto.ProductCategoryDto;
import com.daoudz.InventoryApplication.dto.ProductDto;
import com.daoudz.InventoryApplication.dto.ProductInventorySummaryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.repository.inventoryRepo.ProductRepository;
import com.daoudz.InventoryApplication.service.CategoryService;
import com.daoudz.InventoryApplication.service.InventoryService;
import com.daoudz.InventoryApplication.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final FileStorageProperties fileStorageProperties;
    private final InventoryService inventoryService;


    public ProductServiceImpl(ProductRepository productRepository, CategoryService categoryService, FileStorageProperties fileStorageProperties, InventoryService inventoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.fileStorageProperties = fileStorageProperties;
        this.inventoryService = inventoryService;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findByActive(true);
    }

    @Override
    public Product viewProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Override
    public void saveProduct(Product product) {
        productRepository.save(product);
    }
    @Override
    public Page<Product> findAllWithPagination(Pageable pageable) {
        return productRepository.findByActiveTrueOrderByCreatedAtDesc(pageable);
    }

    @Override
    public Page<Product> findAllArchivedWithPagination(Pageable pageable) {
        return productRepository.findByActiveFalse(pageable);
    }

    @Override
    public Page<Product> searchAndFilter(String keyword, String category, String stockStatus, Pageable pageable, String sortBy) {
        return productRepository.searchAndFilter(keyword, category,  stockStatus, pageable, sortBy);
    }

    @Override
    public Page<Product> searchAndFilterArchived(String keyword, String category, String stockStatus, Pageable pageable, String sortBy) {
        return productRepository.searchAndFilterArchived(keyword, category,  stockStatus, pageable, sortBy);
    }


    @Override
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product createProduct(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setPrice(productDto.getPrice());
        product.setDescription(productDto.getDescription());
        product.setActive(productDto.isActive());
        product.setReorderLevel(productDto.getReorderLevel());
//        handle image upload
        String fileName = StringUtils.cleanPath(Objects.requireNonNull(productDto.getImage().getOriginalFilename()));
        String extension = fileName.substring(fileName.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        product.setImageUrl(uniqueFileName);
        Path path = Paths.get(fileStorageProperties.getDir());
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        try(InputStream inputStream = productDto.getImage().getInputStream()) {
            Path filePath = path.resolve(uniqueFileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        product.setUnit(productDto.getUnit());
        Category category = categoryService.getCategoryByName(productDto.getCategoryName()).orElseThrow(() -> new RuntimeException("Category not found"));
        product.setCategory(category);

        Product savedProduct =  productRepository.save(product);
        inventoryService.createOrUpdateInventory(savedProduct, productDto.getQuantity());
        return savedProduct;
    }

    @Override
    public Product updateProduct(Long id, ProductDto product) {
        Product existingProduct = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setActive(product.isActive());
        existingProduct.setUnit(product.getUnit());
        existingProduct.setReorderLevel(product.getReorderLevel());

        if (product.getImage() != null && !product.getImage().isEmpty()) {
            existingProduct.setImageUrl(product.getImage().getOriginalFilename());

        } else {
            existingProduct.setImageUrl(product.getImageUrl());
        }

        Category category = categoryService.getCategoryByName(product.getCategoryName()).orElseThrow(() -> new RuntimeException("Category not found"));
        existingProduct.setCategory(category);
        Product updatedProduct = productRepository.save(existingProduct);
        inventoryService.createOrUpdateInventory(updatedProduct, product.getQuantity());
        return updatedProduct;
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));

//        delete associated inventory
        inventoryService.deleteInventoryByProduct(product);

//        delete image from filesystem if exists
        String imageUrl = product.getImageUrl();
        if (imageUrl != null && !imageUrl.isBlank()) {
            Path imagePath = Paths.get(fileStorageProperties.getDir(), imageUrl);
           try {
               Files.deleteIfExists(imagePath);
           } catch (IOException e) {
               throw new RuntimeException("Failed to delete image file", e);
           }
        }
//        delete product from database
        productRepository.delete(product);
    }

    @Override
    public void archiveProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    public void unarchiveProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        product.setActive(true);
        productRepository.save(product);
    }

    @Override
    public Long countArchivedProducts() {
        return productRepository.countByActiveFalse();
    }

    @Override
   public List<Product> findAllWithInventory() {
        return productRepository.findByActiveTrueWithInventory();
    }


    @Override
    public ProductDto mapToProductDto(Product product) {
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setPrice(product.getPrice());
        productDto.setDescription(product.getDescription());
        productDto.setImageUrl(product.getImageUrl());
        productDto.setActive(product.isActive());
        productDto.setCreatedAt(product.getCreatedAt());
        productDto.setUpdatedAt(product.getUpdatedAt());
        productDto.setUnit(product.getUnit());

        if (product.getReorderLevel() != null) {
            productDto.setReorderLevel(product.getReorderLevel());
        }

        if (product.getCategory() != null) {
            productDto.setCategoryName(product.getCategory().getName());
        }

        if (product.getInventory() != null) {
            productDto.setQuantity(product.getInventory().getQuantity());
        }

        return productDto;
    }


    public List<Product> findLowStockProducts() {
        return productRepository.findByInventory_QuantityLessThanEqual(5)
                .stream()
                .sorted(Comparator.comparing(p -> p.getInventory().getQuantity()))
                .limit(3)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findLowStockProductsCompareToReorderLevel() {
        return productRepository.findLowStockProducts();
    }

    @Override
    public List<Product> findOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }

    @Override
    public List<ProductInventorySummaryDto> findProductInventorySummary() {
        return productRepository.findProductInventorySummary();
    }

    @Override
    public List<ProductCategoryDto> findProductCategorySummary() {
        return productRepository.findProductCategorySummary();
    }




}
