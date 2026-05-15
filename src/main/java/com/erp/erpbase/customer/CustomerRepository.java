package com.erp.erpbase.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByActiveTrueOrderByNameAsc();

    List<Customer> findAllByOrderByNameAsc();

    Optional<Customer> findByNameIgnoreCase(String name);

    long countByActiveTrue();
}
