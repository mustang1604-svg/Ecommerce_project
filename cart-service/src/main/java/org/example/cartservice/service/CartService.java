package org.example.cartservice.service;

import org.example.cartservice.client.ProductClient;
import org.example.cartservice.dto.CartResponse;
import org.example.cartservice.dto.UpdateCartItemRequest;
import org.example.cartservice.model.Cart;
import org.example.cartservice.model.CartItem;
import org.example.cartservice.repository.CartRepository;
import org.example.common.dto.CartDto;
import org.example.common.dto.ProductDto;
import org.example.common.exception.BadRequestException;
import org.example.common.exception.ResourceNotFoundException;
import org.example.common.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductClient productClient;
    private final SecurityUtils securityUtils;

    public CartService(CartRepository cartRepository, ProductClient productClient, SecurityUtils securityUtils) {
        this.cartRepository = cartRepository;
        this.productClient = productClient;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        return CartResponse.from(getOrCreateCart(securityUtils.getCurrentUserId()));
    }

    @Transactional
    public CartResponse addProduct(Long productId) {
        Long userId = securityUtils.getCurrentUserId();
        Cart cart = getOrCreateCart(userId);
        ProductDto product = productClient.getProduct(productId);

        if (product.stock() <= 0) {
            throw new BadRequestException("Product is out of stock");
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            if (existingItem.getQuantity() + 1 > product.stock()) {
                throw new BadRequestException("Not enough stock available");
            }
            existingItem.setQuantity(existingItem.getQuantity() + 1);
            existingItem.setProductPrice(product.price());
            existingItem.setProductName(product.name());
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProductId(product.id());
            item.setProductName(product.name());
            item.setProductPrice(product.price());
            item.setQuantity(1);
            cart.getItems().add(item);
        }

        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = getCartForUser(securityUtils.getCurrentUserId());
        CartItem item = findCartItem(cart, itemId);
        cart.getItems().remove(item);
        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItemQuantity(Long itemId, UpdateCartItemRequest request) {
        Cart cart = getCartForUser(securityUtils.getCurrentUserId());
        CartItem item = findCartItem(cart, itemId);
        ProductDto product = productClient.getProduct(item.getProductId());

        if (request.quantity() > product.stock()) {
            throw new BadRequestException("Not enough stock available");
        }

        item.setQuantity(request.quantity());
        item.setProductPrice(product.price());
        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional(readOnly = true)
    public CartDto getCartDtoForUser(Long userId) {
        Cart cart = getCartForUser(userId);
        return CartResponse.from(cart).toDto(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getCartForUser(userId);
        cart.getItems().clear();
        cart.recalculateTotalPrice();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUserId(userId);
                    return cartRepository.save(cart);
                });
    }

    private Cart getCartForUser(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user"));
    }

    private CartItem findCartItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));
    }
}
