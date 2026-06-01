package org.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import org.example.orderservice.model.OrderStatus;

public record UpdateOrderStatusRequest(@NotBlank String status) {

    public OrderStatus toStatus() {
        return OrderStatus.valueOf(status.toUpperCase());
    }
}
