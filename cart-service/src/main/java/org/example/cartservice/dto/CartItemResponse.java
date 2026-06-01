package org.example.cartservice.dto;

import java.math.BigDecimal;
import org.example.cartservice.model.CartItem;
import org.example.common.dto.CartItemDto;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        BigDecimal productPrice,
        int quantity,
        BigDecimal subtotal) {

    public static CartItemResponse from(CartItem item) {
        BigDecimal subtotal = item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getProductPrice(),
                item.getQuantity(),
                subtotal);
    }

    public CartItemDto toDto() {
        return new CartItemDto(id, productId, productName, productPrice, quantity, subtotal);
    }
}
