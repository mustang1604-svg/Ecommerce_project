package org.example.productservice.dto;

import jakarta.validation.constraints.Min;

public record StockUpdateRequest(@Min(1) int quantity) {
}
