package org.example.cartservice.client;

import org.example.common.dto.ProductDto;
import org.example.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ProductClient {

    private final WebClient webClient;

    public ProductClient(WebClient.Builder builder, @Value("${app.product-service.url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public ProductDto getProduct(Long productId) {
        ProductDto product = webClient.get()
                .uri("/internal/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .block();
        if (product == null) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }
        return product;
    }
}
