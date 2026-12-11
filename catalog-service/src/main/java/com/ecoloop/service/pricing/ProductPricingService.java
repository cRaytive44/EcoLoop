package com.ecoloop.service.pricing;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecoloop.dto.pricing.CreateProductPricingRequest;
import com.ecoloop.dto.pricing.ProductPricingResponse;
import com.ecoloop.model.pricing.ProductPricing;
import com.ecoloop.repository.ProductPricingRepository;
import com.ecoloop.repository.ProductRepository;
import com.ecoloop.service.exceptions.ProductNotFoundException;
import com.ecoloop.service.exceptions.ProductPricingNotFoundException;

@Service
@Transactional
public class ProductPricingService {
    
    private final ProductPricingRepository productPricingRepository;
    private final ProductRepository productRepository;

    public ProductPricingService(ProductPricingRepository productPricingRepository, ProductRepository productRepository) {
        this.productPricingRepository = productPricingRepository;
        this.productRepository = productRepository;
    }

    public ProductPricingResponse createPricing(UUID productId, CreateProductPricingRequest request) {
        
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        ProductPricing pricing = new ProductPricing(
            productId,
            request.pricePerUnit(),
            request.currency()
        );

        ProductPricing savedPricing = productPricingRepository.save(pricing);

        return ProductPricingResponse.from(savedPricing);
    }

    @Transactional(readOnly = true)
    public ProductPricingResponse getPricing(UUID productId) {
        
        ProductPricing pricing = productPricingRepository.findById(productId)
            .orElseThrow(() -> new ProductPricingNotFoundException(productId));

        return ProductPricingResponse.from(pricing);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculatePrice(UUID productId, BigDecimal actualQuantity) {

        ProductPricing pricing = productPricingRepository.findById(productId)
            .orElseThrow(() -> new ProductPricingNotFoundException(productId));

        return pricing.calculatePrice(actualQuantity);
    }
}
