package com.ecoloop.controller.product;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateAndRetrieveProduct() throws Exception {

        String request = """
            {
                "name": "Organic Apples",
                "description": "Locally sourced organic apples",
                "category": "FRUIT",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": 0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        // Create product
        String response = mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("Organic Apples"))
            .andExpect(jsonPath("$.category").value("FRUIT"))
            .andExpect(jsonPath("$.unit").value("KILOGRAM"))
            .andExpect(jsonPath("$.active").value(true))
            .andReturn()
            .getResponse()
            .getContentAsString();

        // Extract the generated ID
        String productId = com.jayway.jsonpath.JsonPath
            .read(response, "$.id");

        // Retrieve the product
        mockMvc.perform(get("/api/v1/products/{id}", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(productId))
            .andExpect(jsonPath("$.name").value("Organic Apples"));
    }

    @Test
    void shouldRejectProductWithBlankName() throws Exception {

        String request = """
            {
                "name": " ",
                "description": "Invalid product",
                "category": "FRUIT",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": 0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectProductWithMissingCategory() throws Exception {

        String request = """
            {
                "name": "Organic Apples",
                "description": "Locally sourced organic apples",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": 0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectProductWithNegativeMinimumQuantity() throws Exception {

        String request = """
            {
                "name": "Organic Apples",
                "description": "Locally sourced organic apples",
                "category": "FRUIT",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": -0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnDetailedValidationErrors() throws Exception {

        String request = """
            {
                "name": "",
                "description": "Invalid product",
                "category": "FRUIT",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": 0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.path").value("/api/v1/products"))
            .andExpect(jsonPath("$.details.name")
                .value("Product name is required"));
    }

    @Test
    void shouldReturnDetailedNotFoundError() throws Exception {

        String missingId = java.util.UUID.randomUUID().toString();

        mockMvc.perform(get("/api/v1/products/{id}", missingId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message")
                .value("Product not found: " + missingId))
            .andExpect(jsonPath("$.path")
                .value("/api/v1/products/" + missingId));
    }

    @Test
    void shouldReturnDetailedErrorForInvalidEnum() throws Exception {

        String request = """
            {
                "name": "Organic Apples",
                "description": "Locally sourced organic apples",
                "category": "FOOD",
                "unit": "KILOGRAM",
                "minimumOrderQuantity": 0.500,
                "orderQuantityIncrement": 0.250
            }
            """;

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message")
                .value("Request body is invalid or contains an unsupported value"));
    }
}