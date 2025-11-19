package com.daoudz.InventoryApplication.repository.inventoryRepo;

import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepositoryCustom {
    Page<Product> searchAndFilter(
            String keyword,
            String category,
            String stockStatus,
            Pageable pageable,
            String sortBy
    );

    Page<Product> searchAndFilterArchived(
            String keyword,
            String category,
            String stockStatus,
            Pageable pageable,
            String sortBy
    );
}
