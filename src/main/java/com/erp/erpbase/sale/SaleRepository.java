package com.erp.erpbase.sale;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    Optional<Sale> findByOrderNumber(String orderNumber);

    @EntityGraph(attributePaths = "customer")
    List<Sale> findTop50ByStatusOrderBySaleDateDesc(SaleStatus status);

    @Query("""
            SELECT DISTINCT s FROM Sale s
            LEFT JOIN FETCH s.customer
            LEFT JOIN FETCH s.items i
            LEFT JOIN FETCH i.product
            WHERE s.id = :id
            """)
    Optional<Sale> findDetailedById(@Param("id") Long id);

    @Query("""
            SELECT s FROM Sale s
            LEFT JOIN FETCH s.customer
            WHERE s.status = :status
            ORDER BY s.saleDate DESC
            """)
    List<Sale> findRecentWithCustomer(@Param("status") SaleStatus status, Pageable pageable);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE s.status = :status AND s.saleDate >= :from AND s.saleDate < :to")
    BigDecimal sumTotalBetween(SaleStatus status, LocalDateTime from, LocalDateTime to);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.status = :status AND s.saleDate >= :from AND s.saleDate < :to")
    long countBetween(SaleStatus status, LocalDateTime from, LocalDateTime to);
}
