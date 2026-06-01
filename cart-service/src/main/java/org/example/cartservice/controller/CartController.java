package org.example.cartservice.controller;

import jakarta.validation.Valid;
import org.example.cartservice.dto.CartResponse;
import org.example.cartservice.dto.UpdateCartItemRequest;
import org.example.cartservice.service.CartService;
import org.example.common.dto.CartDto;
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
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart() {
        return cartService.getCart();
    }

    @PostMapping("/add/{productId}")
    public CartResponse addProduct(@PathVariable Long productId) {
        return cartService.addProduct(productId);
    }

    @DeleteMapping("/remove/{id}")
    public CartResponse removeItem(@PathVariable Long id) {
        return cartService.removeItem(id);
    }

    @PutMapping("/update/{id}")
    public CartResponse updateItem(@PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItemQuantity(id, request);
    }
}

@RestController
@RequestMapping("/internal/cart")
class InternalCartController {

    private final CartService cartService;

    InternalCartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{userId}")
    public CartDto getCart(@PathVariable Long userId) {
        return cartService.getCartDtoForUser(userId);
    }

    @DeleteMapping("/{userId}")
    public void clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
    }
}
