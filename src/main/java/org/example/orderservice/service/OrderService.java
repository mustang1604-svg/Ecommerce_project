package org.example.orderservice.service;

import java.time.LocalDateTime;
import java.util.List;
import org.example.cartservice.model.Cart;
import org.example.cartservice.model.CartItem;
import org.example.cartservice.service.CartService;
import org.example.common.exception.BadRequestException;
import org.example.common.exception.ResourceNotFoundException;
import org.example.common.security.SecurityUtils;
import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.model.Order;
import org.example.orderservice.model.OrderItem;
import org.example.orderservice.model.OrderStatus;
import org.example.orderservice.repository.OrderRepository;
import org.example.productservice.repository.ProductRepository;
import org.example.userservice.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final SecurityUtils securityUtils;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartService cartService,
            SecurityUtils securityUtils,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.securityUtils = securityUtils;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse checkout() {
        User user = securityUtils.getCurrentUser();
        Cart cart = cartService.getCartEntityForUser(user);

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        for (CartItem cartItem : cart.getItems()) {
            var product = cartItem.getProduct();
            if (cartItem.getQuantity() > product.getStock()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalPrice(cart.getTotalPrice());

        for (CartItem cartItem : cart.getItems()) {
            var product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            order.getItems().add(orderItem);
        }

        Order saved = orderRepository.save(order);
        cartService.clearCart(cart);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders() {
        User user = securityUtils.getCurrentUser();
        return orderRepository.findByUserWithItems(user).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        User user = securityUtils.getCurrentUser();
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));

        if (!order.getUser().getId().equals(user.getId())
                && user.getRole() != org.example.userservice.model.Role.ADMIN) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllWithItems().stream()
                .map(OrderResponse::from)
                .toList();
    }
}
