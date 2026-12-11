package com.ecoloop.controller.pricing;

import com.ecoloop.dto.pricing.CreateProductPricingRequest;
import com.ecoloop.dto.pricing.ProductPricingResponse;
import com.ecoloop.service.pricing.ProductPricingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products/{productId}/pricing")
public class ProductPricingController {

    private final ProductPricingService pricingService;

    public ProductPricingController(
        ProductPricingService pricingService
    ) {
        this.pricingService = pricingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductPricingResponse createPricing(
        @PathVariable UUID productId,
        @Valid @RequestBody CreateProductPricingRequest request
    ) {
        return pricingService.createPricing(productId, request);
    }

    @GetMapping
    public ProductPricingResponse getPricing(
        @PathVariable UUID productId
    ) {
        return pricingService.getPricing(productId);
    }

    @GetMapping("/calculate")
    public BigDecimal calculatePrice(
        @PathVariable UUID productId,
        @RequestParam BigDecimal quantity
    ) {
        return pricingService.calculatePrice(productId, quantity);
    }
}
