package com.ecoloop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecoloop.model.product.Product;
import com.ecoloop.model.product.ProductCategory;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    
    List<Product> findByActiveTrue();
    
    List<Product> findByCategoryAndActiveTrue(ProductCategory category);
}
