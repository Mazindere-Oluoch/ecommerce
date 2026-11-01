package com.nderitu.ecommerce.repository;

import com.nderitu.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductRepository extends JpaRepository <Product, Long> {
    Page<Product> findByProductNameContainingIgnoreCase(String search, Pageable page);

    boolean existsByProductNameIgnoreCase(String productName);

    boolean existsByProductNameIgnoreCaseAndIdNot(String productName, Long id);
}
