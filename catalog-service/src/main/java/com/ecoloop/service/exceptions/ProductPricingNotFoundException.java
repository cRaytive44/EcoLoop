package com.ecoloop.service.exceptions;

import java.util.UUID;

public class ProductPricingNotFoundException extends RuntimeException {
    
    public ProductPricingNotFoundException(UUID productId) {
        super("Pricing not found for product: " + productId);
    }
    
}
