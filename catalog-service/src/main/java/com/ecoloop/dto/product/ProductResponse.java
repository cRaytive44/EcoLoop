package com.ecoloop.dto.product;

import java.math.BigDecimal;
import java.util.UUID;

import com.ecoloop.model.product.Product;
import com.ecoloop.model.product.ProductCategory;
import com.ecoloop.model.product.ProductUnit;

public record ProductResponse(
    UUID id,
    String name,
    String description,
    ProductCategory category,
    ProductUnit unit,
    BigDecimal minimumOrderQuantity,
    BigDecimal orderQuantityIncrement,
    boolean active
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getCategory(),
            product.getUnit(),
            product.getMinimumOrderQuantity(),
            product.getOrderQuantityIncrement(),
            product.isActive()
        );
    }
}
