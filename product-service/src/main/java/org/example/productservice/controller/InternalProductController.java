package org.example.productservice.controller;

import jakarta.validation.Valid;
import org.example.common.dto.ProductDto;
import org.example.productservice.dto.StockUpdateRequest;
import org.example.productservice.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/products")
public class InternalProductController {

    private final ProductService productService;

    public InternalProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ProductDto getProduct(@PathVariable Long id) {
        return productService.getProductDto(id);
    }

    @PostMapping("/{id}/decrease-stock")
    public ProductDto decreaseStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return productService.decreaseStock(id, request.quantity());
    }
}
