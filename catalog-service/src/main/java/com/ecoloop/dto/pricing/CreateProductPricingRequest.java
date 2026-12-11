package com.ecoloop.dto.pricing;

import java.math.BigDecimal;
import java.util.Currency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateProductPricingRequest (
    @NotNull(message = "Price per unit is required")
    @DecimalMin(
        value = "0.0",
        inclusive = false,
        message = "Price per unit must be positive"
    )
    BigDecimal pricePerUnit,

    @NotNull(message = "Currency is required")
    Currency currency
){   
}
