package org.example.productservice.dto;

import java.math.BigDecimal;
import org.example.common.dto.ProductDto;
import org.example.productservice.model.Product;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        Long categoryId,
        String categoryName) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null);
    }

    public ProductDto toDto() {
        return new ProductDto(id, name, description, price, stock, categoryId, categoryName);
    }
}
