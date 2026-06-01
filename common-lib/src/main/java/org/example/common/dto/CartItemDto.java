package org.example.common.dto;

import java.math.BigDecimal;

public record CartItemDto(
        Long id,
        Long productId,
        String productName,
        BigDecimal productPrice,
        int quantity,
        BigDecimal subtotal) {
}
