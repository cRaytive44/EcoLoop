
package com.ecoloop.service.pricing;

import com.ecoloop.dto.pricing.CreateProductPricingRequest;
import com.ecoloop.dto.pricing.ProductPricingResponse;
import com.ecoloop.model.pricing.ProductPricing;
import com.ecoloop.repository.ProductPricingRepository;
import com.ecoloop.repository.ProductRepository;
import com.ecoloop.service.exceptions.ProductNotFoundException;
import com.ecoloop.service.exceptions.ProductPricingNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductPricingServiceTest {

    @Mock
    private ProductPricingRepository pricingRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductPricingService pricingService;

    @Test
    void shouldCreatePricing() {

        UUID productId = UUID.randomUUID();

        CreateProductPricingRequest request =
            new CreateProductPricingRequest(
                new BigDecimal("12.0000"),
                Currency.getInstance("EUR")
            );

        when(productRepository.existsById(productId)).thenReturn(true);

        when(pricingRepository.save(any(ProductPricing.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ProductPricingResponse response =
            pricingService.createPricing(productId, request);

        assertThat(response.productId()).isEqualTo(productId);
        assertThat(response.pricePerUnit())
            .isEqualByComparingTo("12.0000");
        assertThat(response.currency())
            .isEqualTo(Currency.getInstance("EUR"));

        verify(productRepository).existsById(productId);
        verify(pricingRepository).save(any(ProductPricing.class));
    }

    @Test
    void shouldNotCreatePricingForNonexistentProduct() {

        UUID productId = UUID.randomUUID();

        CreateProductPricingRequest request =
            new CreateProductPricingRequest(
                new BigDecimal("12.0000"),
                Currency.getInstance("EUR")
            );

        when(productRepository.existsById(productId)).thenReturn(false);

        assertThatThrownBy(
            () -> pricingService.createPricing(productId, request)
        )
            .isInstanceOf(ProductNotFoundException.class);

        verify(pricingRepository, never()).save(any());
    }

    @Test
    void shouldCalculatePriceUsingActualQuantity() {

        UUID productId = UUID.randomUUID();

        ProductPricing pricing = new ProductPricing(
            productId,
            new BigDecimal("12.0000"),
            Currency.getInstance("EUR")
        );

        when(pricingRepository.findById(productId))
            .thenReturn(Optional.of(pricing));

        BigDecimal result = pricingService.calculatePrice(
            productId,
            new BigDecimal("0.735")
        );

        assertThat(result).isEqualByComparingTo("8.82");
    }

    @Test
    void shouldThrowExceptionWhenPricingDoesNotExist() {

        UUID productId = UUID.randomUUID();

        when(pricingRepository.findById(productId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> pricingService.getPricing(productId))
            .isInstanceOf(ProductPricingNotFoundException.class);
    }
}
