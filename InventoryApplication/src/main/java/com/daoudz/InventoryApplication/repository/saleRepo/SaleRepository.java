package com.daoudz.InventoryApplication.repository.saleRepo;

import com.daoudz.InventoryApplication.entity.sale.Sale;
import com.daoudz.InventoryApplication.enums.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    Sale findSaleById(Long id);
    Page<Sale> findAll(Pageable pageable);

    @Query("SELECT s FROM Sale s WHERE s.saleDate BETWEEN :start AND :end")
    List<Sale> findSalesBetween(LocalDateTime start, LocalDateTime end);
    List<Sale> findByStatus(SaleStatus status);
    Sale findTopByOrderBySaleDateDesc();
    List<Sale> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT s FROM Sale s
            WHERE (:keyword IS NULL OR LOWER(s.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:status IS NULL OR s.status = :status)
            AND s.saleDate >= :startDate
            AND s.saleDate < :endDate
""")
    Page<Sale> searchSales(
            @Param("keyword") String keyword,
            @Param("status") SaleStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    @Query("SELECT s FROM Sale s ORDER BY s.saleDate DESC")
    List<Sale> findRecentSales(Pageable pageable);
}
