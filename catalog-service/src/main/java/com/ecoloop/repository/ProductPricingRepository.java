package com.ecoloop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecoloop.model.pricing.ProductPricing;

import java.util.UUID;

public interface ProductPricingRepository extends JpaRepository<ProductPricing, UUID> {
    
}
