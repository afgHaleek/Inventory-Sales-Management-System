package com.daoudz.InventoryApplication.repository.inventoryRepo;

import com.daoudz.InventoryApplication.entity.productAndInventory.Inventory;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProduct(Product product);
}

