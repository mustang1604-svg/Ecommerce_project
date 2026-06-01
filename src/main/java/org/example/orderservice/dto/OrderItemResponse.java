package org.example.orderservice.dto;

import java.math.BigDecimal;
import org.example.orderservice.model.OrderItem;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productName,
        int quantity,
        BigDecimal price,
        BigDecimal subtotal) {

    public static OrderItemResponse from(OrderItem item) {
        BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPrice(),
                subtotal);
    }
}
