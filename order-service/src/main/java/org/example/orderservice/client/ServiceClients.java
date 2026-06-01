package org.example.orderservice.client;

import org.example.common.dto.CartDto;
import org.example.common.dto.ProductDto;
import org.example.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ServiceClients {

    private final WebClient cartClient;
    private final WebClient productClient;

    public ServiceClients(
            WebClient.Builder builder,
            @Value("${app.cart-service.url}") String cartUrl,
            @Value("${app.product-service.url}") String productUrl) {
        this.cartClient = builder.baseUrl(cartUrl).build();
        this.productClient = builder.baseUrl(productUrl).build();
    }

    public CartDto getCart(Long userId) {
        CartDto cart = cartClient.get()
                .uri("/internal/cart/{userId}", userId)
                .retrieve()
                .bodyToMono(CartDto.class)
                .block();
        if (cart == null) {
            throw new ResourceNotFoundException("Cart not found for user: " + userId);
        }
        return cart;
    }

    public void clearCart(Long userId) {
        cartClient.delete()
                .uri("/internal/cart/{userId}", userId)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public ProductDto decreaseStock(Long productId, int quantity) {
        return productClient.post()
                .uri("/internal/products/{id}/decrease-stock", productId)
                .bodyValue(new StockUpdateRequest(quantity))
                .retrieve()
                .bodyToMono(ProductDto.class)
                .block();
    }
}
