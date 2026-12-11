package com.ecoloop.service.product;

import com.ecoloop.dto.product.CreateProductRequest;
import com.ecoloop.dto.product.ProductResponse;
import com.ecoloop.model.product.Product;
import com.ecoloop.model.product.ProductCategory;
import com.ecoloop.model.product.ProductUnit;
import com.ecoloop.repository.ProductRepository;
import com.ecoloop.service.exceptions.ProductNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private CreateProductRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateProductRequest(
            "Organic Apples",
            "Locally sourced organic apples",
            ProductCategory.FRUIT,
            ProductUnit.KILOGRAM,
            new BigDecimal("0.500"),
            new BigDecimal("0.250")
        );
    }

    @Test
    void shouldCreateProduct() {
        when(productRepository.save(any(Product.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.createProduct(validRequest);

        ArgumentCaptor<Product> captor =
            ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        Product savedProduct = captor.getValue();

        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Organic Apples");
        assertThat(response.category()).isEqualTo(ProductCategory.FRUIT);
        assertThat(response.unit()).isEqualTo(ProductUnit.KILOGRAM);
        assertThat(response.active()).isTrue();

        assertThat(savedProduct.getName()).isEqualTo("Organic Apples");
    }

    @Test
    void shouldRetrieveProductById() {
        UUID id = UUID.randomUUID();

        Product product = new Product(
            id,
            "Organic Apples",
            "Locally sourced organic apples",
            ProductCategory.FRUIT,
            ProductUnit.KILOGRAM,
            new BigDecimal("0.500"),
            new BigDecimal("0.250")
        );

        when(productRepository.findById(id))
            .thenReturn(Optional.of(product));

        ProductResponse response = productService.getProduct(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.name()).isEqualTo("Organic Apples");

        verify(productRepository).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(productRepository.findById(id))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProduct(id))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessageContaining(id.toString());

        verify(productRepository).findById(id);
    }
}