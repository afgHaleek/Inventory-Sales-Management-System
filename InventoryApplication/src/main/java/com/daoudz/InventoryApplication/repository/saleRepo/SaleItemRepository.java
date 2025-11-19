package com.daoudz.InventoryApplication.repository.saleRepo;

import com.daoudz.InventoryApplication.dto.ProductSalesDetailDto;
import com.daoudz.InventoryApplication.dto.ProductSoldByCategory;
import com.daoudz.InventoryApplication.dto.TopProductSoldDto;
import com.daoudz.InventoryApplication.entity.sale.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    @Query("""
    SELECT s.customerName, s.saleDate, si.quantity, si.price, s.status
    FROM SaleItem si
    JOIN si.sale s
    WHERE si.product.id = :productId
    AND s.status = 'PAID'
    ORDER BY s.saleDate DESC
""")
    List<Object[]> findSalesDetailsByProductId(@Param("productId") Long productId);

    @Query("""
        SELECT si FROM SaleItem si
        JOIN FETCH si.sale
        JOIN FETCH si.product
    """)
    List<SaleItem> findAllWithSaleAndProduct();

    @Query("""
    SELECT new com.daoudz.InventoryApplication.dto.TopProductSoldDto(
        si.product.name,
        SUM(si.quantity),
        SUM(
            CASE
                WHEN si.sale.status = com.daoudz.InventoryApplication.enums.SaleStatus.PAID
                 THEN CAST(si.price * si.quantity AS BigDecimal)
                WHEN si.sale.status = com.daoudz.InventoryApplication.enums.SaleStatus.REFUNDED
                 THEN CAST( -1 * si.price * si.quantity AS BigDecimal)
                ELSE 0
            END
        )
    )
    FROM SaleItem si
    WHERE si.sale.status IN (
        com.daoudz.InventoryApplication.enums.SaleStatus.PAID,
        com.daoudz.InventoryApplication.enums.SaleStatus.REFUNDED
    )
    GROUP BY si.product.name
    ORDER BY SUM(
        CASE
            WHEN si.sale.status = com.daoudz.InventoryApplication.enums.SaleStatus.PAID THEN si.price * si.quantity
            WHEN si.sale.status = com.daoudz.InventoryApplication.enums.SaleStatus.REFUNDED THEN -1 * si.price * si.quantity
            ELSE 0
        END
    ) DESC
""")
    List<TopProductSoldDto> findTopSellingProductsByRevenue();

    @Query("""
    SELECT new com.daoudz.InventoryApplication.dto.ProductSoldByCategory(
        SUM(si.quantity),
        SUM(CAST(si.price * si.quantity AS BigDecimal)),
        si.product.category.name
    )
    FROM SaleItem si
    WHERE si.product.category.id = :categoryId
    AND si.sale.status = 'PAID'
    GROUP BY si.product.category.name
""")
    ProductSoldByCategory findProductSoldByCategory(@Param("categoryId") Long categoryId);

    @Query("SELECT COALESCE(SUM(si.quantity), 0) " +
            "FROM SaleItem si " +
            "WHERE si.product.id = :productId")
    long getTotalSoldByProductId(@Param("productId") Long productId);







}
