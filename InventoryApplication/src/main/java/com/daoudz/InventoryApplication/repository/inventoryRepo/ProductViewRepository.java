package com.daoudz.InventoryApplication.repository.inventoryRepo;

import com.daoudz.InventoryApplication.entity.productAndInventory.ProductView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductViewRepository extends JpaRepository<ProductView, Long> {

    @Query("SELECT COUNT(pv) FROM ProductView pv WHERE pv.product.id = :productId")
    long countByProductId(@Param("productId") Long productId);
}
