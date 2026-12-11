package com.ecoloop.dto.pricing;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import com.ecoloop.model.pricing.ProductPricing;

public record ProductPricingResponse (
    UUID productId,
    BigDecimal pricePerUnit,
    Currency currency
) {
    public static ProductPricingResponse from(ProductPricing pricing) {
        return new ProductPricingResponse(
            pricing.getProductId(),
            pricing.getPricePerUnit(),
            pricing.getCurrency()
        );
    }
}
