package com.erp.erpbase.product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    List<Product> findAllByOrderByNameAsc();

    List<Product> findByActiveTrueAndQtyGreaterThanOrderByNameAsc(int qty);

    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true AND p.qty > 0
            AND (:q IS NULL OR :q = '' OR
                 LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
                 LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%')) OR
                 LOWER(p.barcode) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY p.name ASC
            """)
    List<Product> searchAvailableForPos(@Param("q") String q);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.qty <= :threshold ORDER BY p.qty ASC")
    List<Product> findLowStock(@Param("threshold") int threshold);

    long countByActiveTrue();

    Optional<Product> findByBarcodeAndActiveTrue(String barcode);
}
