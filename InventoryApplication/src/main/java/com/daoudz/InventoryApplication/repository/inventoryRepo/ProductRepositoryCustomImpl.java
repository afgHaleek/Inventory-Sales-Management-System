package com.daoudz.InventoryApplication.repository.inventoryRepo;

import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.entity.productAndInventory.Inventory;
import com.daoudz.InventoryApplication.entity.productAndInventory.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ProductRepositoryCustomImpl implements ProductRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;


//    helper class for query components
    private static class ProductQueryComponents {
        Root<Product> root;
        Join<Product, Category> categoryJoin;
        Join<Product, Inventory> inventoryJoin;

        public ProductQueryComponents(Root<Product> root, Join<Product, Category> categoryJoin, Join<Product, Inventory> inventoryJoin) {
            this.root = root;
            this.categoryJoin = categoryJoin;
            this.inventoryJoin = inventoryJoin;
        }


}
//end of helper class

    private ProductQueryComponents setupProductJoins(CriteriaQuery<?> query) {
        Root<Product> root = query.from(Product.class);
        Join<Product, Category> categoryJoin = root.join("category", JoinType.LEFT);
        Join<Product, Inventory> inventoryJoin = root.join("inventory", JoinType.LEFT);
        return new ProductQueryComponents(root, categoryJoin, inventoryJoin);
    }



    @Override
    @SuppressWarnings("Duplicates")
   public Page<Product> searchAndFilter(
            String keyword,
            String category,
            String stockStatus,
            Pageable pageable,
            String sortBy
    ) {
       return searchAndFilterInternal(keyword, category, stockStatus, pageable, sortBy, true);
    }

    @Override
    public Page<Product> searchAndFilterArchived(
            String keyword,
            String category,
            String stockStatus,
            Pageable pageable,
            String sortBy
    ) {
        return searchAndFilterInternal(keyword, category, stockStatus, pageable, sortBy, false);
    }


    private List<Predicate> buildProductPredicates(
            CriteriaBuilder cb,
            Root<Product> root,
            Join<Product, Category> categoryJoin,
            Join<Product, Inventory> inventoryJoin,
            String keyword,
            String category,
            String stockStatus,
            boolean isActiveFilter) {

        List<Predicate> predicates = new ArrayList<>();

        // Only active products
        predicates.add(cb.equal(root.get("active"), isActiveFilter));

        // Keyword search across name, description, category name, price (as string)
        if (keyword != null && !keyword.trim().isEmpty()) {
            String likePattern = "%" + keyword.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), likePattern),
                    cb.like(cb.lower(root.get("description")), likePattern),
                    cb.like(cb.lower(categoryJoin.get("name")), likePattern)
            ));

            try {
                double price = Double.parseDouble(keyword);
                predicates.add(cb.equal(root.get("price"), price));
            } catch (NumberFormatException e) {
                // Ignore if keyword is not a valid double
            }
        }

        // Filter by exact category name
        if (category != null && !category.trim().isEmpty()) {
            predicates.add(cb.equal(categoryJoin.get("name"), category));
        }

        // Filter by stock status: "in" = quantity > 0, "out" = quantity = 0 or null
        if (stockStatus != null && !stockStatus.trim().isEmpty()) {
            if (stockStatus.equalsIgnoreCase("in")) {
                predicates.add(cb.greaterThan(inventoryJoin.get("quantity"), 0));
            } else if (stockStatus.equalsIgnoreCase("out")) {
                predicates.add(cb.or(
                        cb.equal(inventoryJoin.get("quantity"), 0),
                        cb.isNull(inventoryJoin.get("quantity"))
                ));
            }
        }

        return predicates;
    }



    private Page<Product> searchAndFilterInternal(
            String keyword,
            String category,
            String stockStatus,
            Pageable pageable,
            String sortBy,
            boolean isActiveFilter
    ) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // Main query - fetch products with filters
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);

        ProductQueryComponents mainQuery = setupProductJoins(cq);

        List<Predicate> predicates = buildProductPredicates(cb, mainQuery.root, mainQuery.categoryJoin, mainQuery.inventoryJoin, keyword, category, stockStatus, isActiveFilter);
        cq.where(predicates.toArray(new Predicate[0]));

        // Sorting logic
        if (sortBy != null) {
            switch (sortBy) {
                case "priceAsc" -> cq.orderBy(cb.asc(mainQuery.root.get("price")));
                case "priceDesc" -> cq.orderBy(cb.desc(mainQuery.root.get("price")));
                case "newest" -> cq.orderBy(cb.desc(mainQuery.root.get("createdAt")));
            }
        }

        TypedQuery<Product> query = entityManager.createQuery(cq);
        query.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
        query.setMaxResults(pageable.getPageSize());

        // Count query - total number of filtered products
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);

        ProductQueryComponents countQueryComponents = setupProductJoins(countQuery);

        List<Predicate> countPredicates = buildProductPredicates(cb, countQueryComponents.root, countQueryComponents.categoryJoin, countQueryComponents.inventoryJoin, keyword, category, stockStatus, isActiveFilter);
        countQuery.select(cb.count(countQueryComponents.root)).where(countPredicates.toArray(new Predicate[0]));

        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(query.getResultList(), pageable, total);

    }




}
