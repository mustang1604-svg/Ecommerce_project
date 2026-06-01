package org.example.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.example.orderservice.model.Order;
import org.example.orderservice.model.OrderStatus;

public record OrderResponse(
        Long id,
        Long userId,
        String username,
        OrderStatus status,
        BigDecimal totalPrice,
        LocalDateTime createdAt,
        List<OrderItemResponse> items) {

    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems().stream().map(OrderItemResponse::from).toList();
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getUsername(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getCreatedAt(),
                items);
    }
}
