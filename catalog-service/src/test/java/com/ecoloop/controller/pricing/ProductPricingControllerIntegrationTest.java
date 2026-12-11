
package com.ecoloop.controller.pricing;

import com.ecoloop.model.product.Product;
import com.ecoloop.model.product.ProductCategory;
import com.ecoloop.model.product.ProductUnit;
import com.ecoloop.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductPricingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    private UUID productId;

    @BeforeEach
    void setUp() {
        Product product = new Product(
            UUID.randomUUID(),
            "Organic Apples",
            "Locally sourced organic apples",
            ProductCategory.FRUIT,
            ProductUnit.KILOGRAM,
            new BigDecimal("0.500"),
            new BigDecimal("0.250")
        );

        productId = productRepository.save(product).getId();
    }

    @Test
    void shouldCreateAndRetrievePricing() throws Exception {

        String request = """
            {
                "pricePerUnit": 12.0000,
                "currency": "EUR"
            }
            """;

        // Create pricing
        mockMvc.perform(post("/api/v1/products/{productId}/pricing", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.productId").value(productId.toString()))
            .andExpect(jsonPath("$.pricePerUnit").value(12.0000))
            .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void shouldCalculatePriceUsingActualQuantity() throws Exception {

        String request = """
            {
                "pricePerUnit": 12.0000,
                "currency": "EUR"
            }
            """;

        mockMvc.perform(post("/api/v1/products/{productId}/pricing", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated());

        mockMvc.perform(get(
                "/api/v1/products/{productId}/pricing/calculate",
                productId
            )
                .param("quantity", "0.735"))
            .andExpect(status().isOk())
            .andExpect(content().string("8.82"));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {

        UUID missingProductId = UUID.randomUUID();

        String request = """
            {
                "pricePerUnit": 12.0000,
                "currency": "EUR"
            }
            """;

        mockMvc.perform(post(
                "/api/v1/products/{productId}/pricing",
                missingProductId
            )
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message")
                .value("Product not found: " + missingProductId));
    }

    @Test
    void shouldRejectNegativePrice() throws Exception {

        String request = """
            {
                "pricePerUnit": -12.0000,
                "currency": "EUR"
            }
            """;

        mockMvc.perform(post("/api/v1/products/{productId}/pricing", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.details.pricePerUnit")
                .value("Price per unit must be positive"));
    }

    @Test
    void shouldRetrieveExistingPricing() throws Exception {

        String request = """
            {
                "pricePerUnit": 12.0000,
                "currency": "EUR"
            }
            """;

        mockMvc.perform(post("/api/v1/products/{productId}/pricing", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/products/{productId}/pricing", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(productId.toString()))
            .andExpect(jsonPath("$.pricePerUnit").value(12.0000));
    }
}
