package org.example.productservice.dto;

public record ProductStatsResponse(
        long totalProducts,
        long lowStockProducts) {
}
