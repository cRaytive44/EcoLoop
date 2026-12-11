package com.ecoloop.model.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    
    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false, unique = true)
    private UUID productId;

    @Column(name = "on_hand_quantity",
            nullable = false, precision = 12, scale = 3)
    private BigDecimal onHandQuantity;

    @Column(name = "reserved_quantity",
            nullable = false, precision = 12, scale = 3)
    private BigDecimal reservedQuantity;

    // JPA
    protected InventoryItem() {
    }

    public InventoryItem(
            UUID id,
            UUID productId,
            BigDecimal onHandQuantity
    ) {
        if (id == null || productId == null) {
            throw new IllegalArgumentException("Inventory ID and product ID are required");
        }

        if (onHandQuantity == null || onHandQuantity.signum() < 0) {
            throw new IllegalArgumentException("On-hand quantity cannot be negative");
        }

        this.id = id;
        this.productId = productId;
        this.onHandQuantity = onHandQuantity;
        this.reservedQuantity = BigDecimal.ZERO;
    }

    public BigDecimal getAvailableQuantity() {
        return onHandQuantity.subtract(reservedQuantity);
    }

    public void addStock(BigDecimal quantity) {
        requirePositiveQuantity(quantity);
        onHandQuantity = onHandQuantity.add(quantity);
    }

    public void reserveStock(BigDecimal quantity) {
        requirePositiveQuantity(quantity);

        if (getAvailableQuantity().compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient available stock to reserve");
        }

        reservedQuantity = reservedQuantity.add(quantity);
    }

    public void releaseStock(BigDecimal quantity) {
        requirePositiveQuantity(quantity);

        if (reservedQuantity.compareTo(quantity) < 0) {
            throw new IllegalStateException("Cannot release more than reserved stock");
        }

        reservedQuantity = reservedQuantity.subtract(quantity);
    }

    public void confirmDispatch(BigDecimal quantity) {
        requirePositiveQuantity(quantity);

        if (reservedQuantity.compareTo(quantity) < 0) {
            throw new IllegalStateException("Cannot dispatch more than reserved stock");
        }

        if (onHandQuantity.compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient physical stock");
        }

        reservedQuantity = reservedQuantity.subtract(quantity);
        onHandQuantity = onHandQuantity.subtract(quantity);
    }

    private void requirePositiveQuantity(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public BigDecimal getOnHandQuantity() {
        return onHandQuantity;
    }

    public BigDecimal getReservedQuantity() {
        return reservedQuantity;
    }
}
