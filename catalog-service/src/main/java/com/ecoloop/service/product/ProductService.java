package com.ecoloop.service.product;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecoloop.dto.product.CreateProductRequest;
import com.ecoloop.dto.product.ProductResponse;
import com.ecoloop.model.product.Product;
import com.ecoloop.repository.ProductRepository;
import com.ecoloop.service.exceptions.ProductNotFoundException;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(CreateProductRequest request) {
        
        Product product = new Product(
            UUID.randomUUID(),
            request.name(),
            request.description(),
            request.category(),
            request.unit(),
            request.minimumOrderQuantity(),
            request.orderQuantityIncrement()
        );

        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(UUID id) {

        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        return ProductResponse.from(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByActiveTrue()
            .stream()
            .map(ProductResponse::from)
            .toList();
    }
}
