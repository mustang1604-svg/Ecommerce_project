package org.example.orderservice.service;

import java.time.LocalDateTime;
import java.util.List;
import org.example.common.dto.CartDto;
import org.example.common.dto.CartItemDto;
import org.example.common.exception.BadRequestException;
import org.example.common.exception.ResourceNotFoundException;
import org.example.common.security.SecurityUtils;
import org.example.orderservice.client.ServiceClients;
import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.dto.OrderStatsResponse;
import org.example.orderservice.dto.UpdateOrderStatusRequest;
import org.example.orderservice.model.Order;
import org.example.orderservice.model.OrderItem;
import org.example.orderservice.model.OrderStatus;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ServiceClients serviceClients;
    private final SecurityUtils securityUtils;

    public OrderService(OrderRepository orderRepository, ServiceClients serviceClients, SecurityUtils securityUtils) {
        this.orderRepository = orderRepository;
        this.serviceClients = serviceClients;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public OrderResponse checkout() {
        Long userId = securityUtils.getCurrentUserId();
        String username = securityUtils.getCurrentUsername();
        CartDto cart = serviceClients.getCart(userId);

        if (cart.items() == null || cart.items().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setUsername(username);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalPrice(cart.totalPrice());

        for (CartItemDto cartItem : cart.items()) {
            serviceClients.decreaseStock(cartItem.productId(), cartItem.quantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(cartItem.productId());
            orderItem.setProductName(cartItem.productName());
            orderItem.setQuantity(cartItem.quantity());
            orderItem.setPrice(cartItem.productPrice());
            order.getItems().add(orderItem);
        }

        Order saved = orderRepository.save(order);
        serviceClients.clearCart(userId);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders() {
        return orderRepository.findByUserIdWithItems(securityUtils.getCurrentUserId()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));

        if (!order.getUserId().equals(securityUtils.getCurrentUserId()) && !securityUtils.isAdmin()) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllWithItems().stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        order.setStatus(request.toStatus());
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderStatsResponse getStats() {
        return new OrderStatsResponse(
                orderRepository.count(),
                orderRepository.countByStatus(OrderStatus.PENDING),
                orderRepository.countByStatus(OrderStatus.CONFIRMED),
                orderRepository.countByStatus(OrderStatus.SHIPPED),
                orderRepository.countByStatus(OrderStatus.CANCELLED));
    }
}
