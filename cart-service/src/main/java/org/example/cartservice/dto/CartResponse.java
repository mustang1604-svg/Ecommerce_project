package org.example.cartservice.dto;

import java.math.BigDecimal;
import java.util.List;
import org.example.cartservice.model.Cart;
import org.example.common.dto.CartDto;

public record CartResponse(
        Long id,
        List<CartItemResponse> items,
        BigDecimal totalPrice) {

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(CartItemResponse::from).toList();
        return new CartResponse(cart.getId(), items, cart.getTotalPrice());
    }

    public CartDto toDto(Long userId) {
        List<org.example.common.dto.CartItemDto> itemDtos = items.stream().map(CartItemResponse::toDto).toList();
        return new CartDto(id, userId, itemDtos, totalPrice);
    }
}
