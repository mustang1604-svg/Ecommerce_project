package org.example.cartservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.cartservice.dto.CartResponse;
import org.example.cartservice.dto.UpdateCartItemRequest;
import org.example.cartservice.service.CartService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get current user's cart")
    public CartResponse getCart() {
        return cartService.getCart();
    }

    @PostMapping("/add/{productId}")
    @Operation(summary = "Add product to cart")
    public CartResponse addProduct(@PathVariable Long productId) {
        return cartService.addProduct(productId);
    }

    @DeleteMapping("/remove/{id}")
    @Operation(summary = "Remove item from cart")
    public CartResponse removeItem(@PathVariable Long id) {
        return cartService.removeItem(id);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update cart item quantity")
    public CartResponse updateItem(@PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItemQuantity(id, request);
    }
}
