package com.ecoloop.service.exceptions;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException{
    
    public ProductNotFoundException(UUID id) {
        super("Product not found: " + id);
    }
}
