package com.ecoloop.repository;

import com.ecoloop.model.inventory.InventoryItem;
import com.ecoloop.model.pricing.ProductPricing;
import com.ecoloop.model.product.Product;
import com.ecoloop.model.product.ProductCategory;
import com.ecoloop.model.product.ProductUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CatalogRepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPricingRepository pricingRepository;

    @Autowired
    private InventoryItemRepository inventoryRepository;

    @Test
    void shouldSaveAndRetrieveProductPricingAndInventory() {

        UUID productId = UUID.randomUUID();

        Product product = new Product(
                productId,
                "Organic Apples",
                "Locally sourced apples",
                ProductCategory.FRUIT,
                ProductUnit.KILOGRAM,
                new BigDecimal("0.250"),
                new BigDecimal("0.050")
        );

        productRepository.save(product);

        ProductPricing pricing = new ProductPricing(
                productId,
                new BigDecimal("12.0000"),
                Currency.getInstance("EUR")
        );

        pricingRepository.save(pricing);

        InventoryItem inventory = new InventoryItem(
                UUID.randomUUID(),
                productId,
                new BigDecimal("100.000")
        );

        inventoryRepository.save(inventory);

        Product savedProduct = productRepository
                .findById(productId)
                .orElseThrow();

        ProductPricing savedPricing = pricingRepository
                .findById(productId)
                .orElseThrow();

        InventoryItem savedInventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow();

        assertThat(savedProduct.getName())
                .isEqualTo("Organic Apples");

        assertThat(savedPricing.getCurrency())
                .isEqualTo(Currency.getInstance("EUR"));

        assertThat(savedPricing.calculatePrice(
                new BigDecimal("0.735")
        )).isEqualByComparingTo("8.82");

        assertThat(savedInventory.getAvailableQuantity())
                .isEqualByComparingTo("100.000");
    }
}