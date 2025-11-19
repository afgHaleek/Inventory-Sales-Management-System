package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.entity.productAndInventory.Inventory;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;

import java.util.Optional;

public interface InventoryService {
    Inventory createOrUpdateInventory(Product product, int quantity);
    Optional<Inventory> getInventoryByProduct(Product product);
    void deleteInventoryByProduct(Product product);
    void saveInventory(Inventory inventory);
}
