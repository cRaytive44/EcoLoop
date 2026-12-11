package com.ecoloop.dto.product;

import java.math.BigDecimal;

import com.ecoloop.model.product.ProductCategory;
import com.ecoloop.model.product.ProductUnit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest (
    @NotBlank(message = "Product name is required")
    @Size(max = 150, message = "Product name cannot exceed 150 characters")
    String name,

    String description,

    @NotNull(message = "Product category is required")
    ProductCategory category,

    @NotNull(message = "Product unit is required")
    ProductUnit unit,

    @NotNull(message = "Minimum order quantity is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Minimum order quantity must be positive")
    BigDecimal minimumOrderQuantity,

    @NotNull(message = "Order quantity increment is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Order quantity increment must be positive")
    BigDecimal orderQuantityIncrement
) {
}