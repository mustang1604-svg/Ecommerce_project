package org.example.productservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.example.productservice.dto.ProductRequest;
import org.example.productservice.dto.ProductResponse;
import org.example.productservice.model.Product;
import org.example.productservice.repository.CategoryRepository;
import org.example.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_shouldPersistProduct() {
        ProductRequest request = new ProductRequest(
                "Test Product",
                "Description",
                new BigDecimal("99.99"),
                10,
                null);

        Product saved = new Product();
        saved.setId(1L);
        saved.setName(request.name());
        saved.setDescription(request.description());
        saved.setPrice(request.price());
        saved.setStock(request.stock());

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductResponse response = productService.createProduct(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Test Product");
        assertThat(response.price()).isEqualByComparingTo("99.99");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getProduct_shouldReturnProduct() {
        Product product = new Product();
        product.setId(5L);
        product.setName("Phone");
        product.setPrice(new BigDecimal("500.00"));
        product.setStock(3);

        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProduct(5L);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.name()).isEqualTo("Phone");
    }
}
