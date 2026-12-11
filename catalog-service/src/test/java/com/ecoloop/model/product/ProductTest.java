package com.ecoloop.model.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    
    @Test
    void shouldCreateValidProduct() {
        Product product = new Product(
                UUID.randomUUID(),
                "Organic Apples",
                "Locally sourced apples",
                ProductCategory.FRUIT,
                ProductUnit.KILOGRAM,
                new BigDecimal("0.250"),
                new BigDecimal("0.050")
        );

        assertEquals("Organic Apples", product.getName());
        assertEquals(ProductUnit.KILOGRAM, product.getUnit());
        assertTrue(product.isActive());
    }

    @Test
    void shouldRejectBlankProductName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        UUID.randomUUID(),
                        " ",
                        "Invalid product",
                        ProductCategory.FRUIT,
                        ProductUnit.KILOGRAM,
                        new BigDecimal("0.250"),
                        new BigDecimal("0.050")
                )
        );
    }

    @Test
    void shouldDeactivateProduct() {
        Product product = new Product(
                UUID.randomUUID(),
                "Organic Apples",
                "Locally sourced apples",
                ProductCategory.FRUIT,
                ProductUnit.KILOGRAM,
                new BigDecimal("0.250"),
                new BigDecimal("0.050")
        );

        product.deactivate();

        assertFalse(product.isActive());
    }
}
