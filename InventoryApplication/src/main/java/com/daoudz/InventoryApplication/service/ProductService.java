package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.dto.ProductCategoryDto;
import com.daoudz.InventoryApplication.dto.ProductDto;
import com.daoudz.InventoryApplication.dto.ProductInventorySummaryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> getAllProducts();
    Product viewProduct(Long id);
    void saveProduct(Product product);
   Optional<Product> getProductById(Long id);
    Product createProduct(ProductDto product);
    Product updateProduct(Long id, ProductDto product);
    void deleteProduct(Long id);
    void archiveProduct(Long id);
    void unarchiveProduct(Long id);
    Long countArchivedProducts();
    ProductDto mapToProductDto(Product product);
    Page<Product> findAllWithPagination(Pageable pageable);
    Page<Product> findAllArchivedWithPagination(Pageable pageable);
    List<Product> findAllWithInventory();
    //    Page<Product> searchActiveProducts(String keyword, Pageable pageable);
    Page<Product> searchAndFilter(String keyword, String category, String stockStatus, Pageable pageable, String sortBy);
    Page<Product> searchAndFilterArchived(String keyword, String category, String stockStatus, Pageable pageable, String sortBy);
    List<Product> findLowStockProducts();
    List<Product> findLowStockProductsCompareToReorderLevel();
    List<Product> findOutOfStockProducts();
    List<ProductInventorySummaryDto> findProductInventorySummary();
    List<ProductCategoryDto> findProductCategorySummary();

}
