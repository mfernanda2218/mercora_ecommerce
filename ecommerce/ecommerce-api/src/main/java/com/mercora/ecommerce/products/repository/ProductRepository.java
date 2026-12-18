package com.mercora.ecommerce.products.repository;

import com.mercora.ecommerce.products.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByActiveTrueAndStockLessThanEqual(Integer stock);

    List<Product> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);
}
