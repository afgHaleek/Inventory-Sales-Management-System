package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.entity.productAndInventory.Inventory;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import com.daoudz.InventoryApplication.repository.inventoryRepo.InventoryRepository;
import com.daoudz.InventoryApplication.service.InventoryService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }
    @Override
    public Inventory createOrUpdateInventory(Product product, int quantity) {
        Optional<Inventory> existingInventory = inventoryRepository.findByProduct(product);
        Inventory inventory;

        if (existingInventory.isPresent()) {
            inventory = existingInventory.get();
            inventory.setQuantity(quantity);

        } else {
            inventory = new Inventory();
            inventory.setProduct(product);
            inventory.setQuantity(quantity);

        }

        return inventoryRepository.save(inventory);
    }

    @Override
    public Optional<Inventory> getInventoryByProduct(Product product) {
        return inventoryRepository.findByProduct(product);
    }

    @Override
    public void deleteInventoryByProduct(Product product) {
        inventoryRepository.findByProduct(product).ifPresent(inventoryRepository::delete);
    }

    @Override
    public void saveInventory(Inventory inventory) {
         inventoryRepository.save(inventory);
    }
}
