package com.ecoloop.model.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductPricingTest {

    @Test
    void shouldCalculatePriceUsingActualPackedWeight() {
        ProductPricing pricing = new ProductPricing(
                UUID.randomUUID(),
                new BigDecimal("12.00"),
                Currency.getInstance("EUR")
        );

        BigDecimal result = pricing.calculatePrice(
                new BigDecimal("0.735")
        );

        assertEquals(new BigDecimal("8.82"), result);
    }

    @Test
    void shouldRoundFinalPriceToTwoDecimalPlaces() {
        ProductPricing pricing = new ProductPricing(
                UUID.randomUUID(),
                new BigDecimal("12.99"),
                Currency.getInstance("EUR")
        );

        BigDecimal result = pricing.calculatePrice(
                new BigDecimal("0.333")
        );

        assertEquals(new BigDecimal("4.33"), result);
    }

    @Test
    void shouldRejectZeroQuantity() {
        ProductPricing pricing = new ProductPricing(
                UUID.randomUUID(),
                new BigDecimal("12.00"),
                Currency.getInstance("EUR")
        );

        assertThrows(IllegalArgumentException.class, () ->
                pricing.calculatePrice(BigDecimal.ZERO)
        );
    }
}
