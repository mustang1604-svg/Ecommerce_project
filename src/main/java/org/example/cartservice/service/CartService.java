package org.example.cartservice.service;

import org.example.cartservice.dto.CartResponse;
import org.example.cartservice.dto.UpdateCartItemRequest;
import org.example.cartservice.model.Cart;
import org.example.cartservice.model.CartItem;
import org.example.cartservice.repository.CartRepository;
import org.example.common.exception.BadRequestException;
import org.example.common.exception.ResourceNotFoundException;
import org.example.common.security.SecurityUtils;
import org.example.productservice.model.Product;
import org.example.productservice.service.ProductService;
import org.example.userservice.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final SecurityUtils securityUtils;

    public CartService(CartRepository cartRepository, ProductService productService, SecurityUtils securityUtils) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        Cart cart = getOrCreateCart(securityUtils.getCurrentUser());
        return CartResponse.from(cart);
    }

    @Transactional
    public CartResponse addProduct(Long productId) {
        User user = securityUtils.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        Product product = productService.findProduct(productId);

        if (product.getStock() <= 0) {
            throw new BadRequestException("Product is out of stock");
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            if (existingItem.getQuantity() + 1 > product.getStock()) {
                throw new BadRequestException("Not enough stock available");
            }
            existingItem.setQuantity(existingItem.getQuantity() + 1);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(1);
            cart.getItems().add(item);
        }

        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        User user = securityUtils.getCurrentUser();
        Cart cart = getCartForUser(user);
        CartItem item = findCartItem(cart, itemId);
        cart.getItems().remove(item);
        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItemQuantity(Long itemId, UpdateCartItemRequest request) {
        User user = securityUtils.getCurrentUser();
        Cart cart = getCartForUser(user);
        CartItem item = findCartItem(cart, itemId);

        if (request.quantity() > item.getProduct().getStock()) {
            throw new BadRequestException("Not enough stock available");
        }

        item.setQuantity(request.quantity());
        cart.recalculateTotalPrice();
        return CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public Cart getCartEntityForUser(User user) {
        return getCartForUser(user);
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cart.recalculateTotalPrice();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    private Cart getCartForUser(User user) {
        return cartRepository.findByUserIdWithItems(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user"));
    }

    private CartItem findCartItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));
    }
}
