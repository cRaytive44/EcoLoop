package com.ecoloop.model.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT") 
    private String description;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false, length = 50)
    private ProductCategory category;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false, length = 30)
    private ProductUnit unit;

    @Column(name = "minimum_order_quantity",
            nullable = false, precision = 12, scale = 3)
    private BigDecimal minimumOrderQuantity;

    @Column(name = "order_quantity_increment",
            nullable = false, precision = 12, scale = 3)
    private BigDecimal orderQuantityIncrement;

    @Column(nullable = false)
    private boolean active;

    // JPA
    protected Product() {
    }

    public Product(
        UUID id, 
        String name, 
        String description, 
        ProductCategory category, 
        ProductUnit unit,
        BigDecimal minimumOrderQuantity, 
        BigDecimal orderQuantityIncrement
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (category == null || unit == null) {
            throw new IllegalArgumentException("Product category and unit are required");
        }

        if (minimumOrderQuantity == null || minimumOrderQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Minimum order quantity must be positive");
        }

        if (orderQuantityIncrement == null || orderQuantityIncrement.signum() <= 0) {
            throw new IllegalArgumentException("Order quantity increment must be positive");
        }
        
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.unit = unit;
        this.minimumOrderQuantity = minimumOrderQuantity;
        this.orderQuantityIncrement = orderQuantityIncrement;
        this.active = true;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public ProductUnit getUnit() {
        return unit;
    }

    public BigDecimal getMinimumOrderQuantity() {
        return minimumOrderQuantity;
    }

    public BigDecimal getOrderQuantityIncrement() {
        return orderQuantityIncrement;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void validateRequestedQuantity(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive");
        }

        if (quantity.compareTo(minimumOrderQuantity) < 0) {
            throw new IllegalArgumentException("Requested quantity is below the minimum order quantity");
        }

        BigDecimal remainder = quantity.subtract(minimumOrderQuantity).remainder(orderQuantityIncrement);
        
        if (remainder.signum() != 0) {
            throw new IllegalArgumentException("Requested quantity does not align with the order quantity increment");
        }
    }
}
