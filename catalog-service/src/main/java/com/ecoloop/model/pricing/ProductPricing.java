package com.ecoloop.model.pricing;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.UUID;

import com.ecoloop.model.shared.CurrencyConverter;

@Entity 
@Table(name = "product_pricing")
public class ProductPricing {
    
    @Id
    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "price_per_unit",
            nullable = false, precision = 12, scale = 4)
    private BigDecimal pricePerUnit;

    @Convert(converter = CurrencyConverter.class)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    // JPA
    protected ProductPricing() {
    }

    public ProductPricing(
            UUID productId,
            BigDecimal pricePerUnit,
            Currency currency
    ) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        if (pricePerUnit == null || pricePerUnit.signum() <= 0) {
            throw new IllegalArgumentException("Price per unit must be positive");
        }

        if (currency == null) {
            throw new IllegalArgumentException("Currency is required");
        }

        this.productId = productId;
        this.pricePerUnit = pricePerUnit;
        this.currency = currency;
    }

    public BigDecimal calculatePrice(BigDecimal actualQuantity) {
        if (actualQuantity == null || actualQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Actual quantity must be positive");
        }

        return pricePerUnit
                .multiply(actualQuantity)
                .setScale(
                        currency.getDefaultFractionDigits(),
                        RoundingMode.HALF_UP
                );
    }

    public UUID getProductId() {
        return productId;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public Currency getCurrency() {
        return currency;
    }
}
