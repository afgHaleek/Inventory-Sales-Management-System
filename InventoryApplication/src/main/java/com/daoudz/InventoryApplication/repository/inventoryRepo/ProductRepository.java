package com.daoudz.InventoryApplication.repository.inventoryRepo;

import com.daoudz.InventoryApplication.dto.ProductCategoryDto;
import com.daoudz.InventoryApplication.dto.ProductInventorySummaryDto;
import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, ProductRepositoryCustom {
    Optional<Product> findByName(String name);
    List<Product> findByCategory(Category category);
    List<Product> findByActive(boolean active);
    @EntityGraph(attributePaths = {"category", "inventory"})
    Page<Product> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    Page<Product> findByActiveFalse(Pageable pageable);
    long countByCategoryId(Long categoryId);
    @Query("SELECT p FROM Product p JOIN FETCH p.inventory WHERE p.active = true")
    List<Product> findByActiveTrueWithInventory();
    Long countByActiveFalse();
    List<Product> findByInventory_Quantity(int quantity);
    List<Product> findByInventory_QuantityLessThanEqual(int quantity);

    @Query("SELECT p FROM Product p WHERE p.inventory.quantity <= p.reorderLevel")
    List<Product> findLowStockProducts();
    @Query("SELECT p FROM Product p WHERE p.inventory.quantity = 0")
    List<Product> findOutOfStockProducts();
    @Query("SELECT new com.daoudz.InventoryApplication.dto.ProductInventorySummaryDto(p.name, i.quantity) FROM Product p Join p.inventory i")
    List<ProductInventorySummaryDto> findProductInventorySummary();
    @Query("SELECT new com.daoudz.InventoryApplication.dto.ProductCategoryDto(c.name, COUNT(p.id)) FROM Product p JOIN p.category c GROUP BY c.name ORDER BY COUNT(p.id) DESC")
    List<ProductCategoryDto> findProductCategorySummary();
}
