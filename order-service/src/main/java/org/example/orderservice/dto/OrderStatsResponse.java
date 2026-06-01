package org.example.orderservice.dto;

public record OrderStatsResponse(
        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long shippedOrders,
        long cancelledOrders) {
}
