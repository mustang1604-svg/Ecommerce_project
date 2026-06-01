package org.example.cartservice.dto;

import java.math.BigDecimal;
import java.util.List;
import org.example.cartservice.model.Cart;
import org.example.cartservice.model.CartItem;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        BigDecimal productPrice,
        int quantity,
        BigDecimal subtotal) {

    public static CartItemResponse from(CartItem item) {
        BigDecimal subtotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getPrice(),
                item.getQuantity(),
                subtotal);
    }
}
