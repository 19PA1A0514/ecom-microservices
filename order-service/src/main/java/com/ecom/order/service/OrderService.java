package com.ecom.order.service;

import com.ecom.order.client.ProductClient;
import com.ecom.order.client.UserClient;
import com.ecom.order.dto.OrderResponse;
import com.ecom.order.dto.ProductDto;
import com.ecom.order.dto.UserDto;
import com.ecom.order.entity.CartItem;
import com.ecom.order.entity.Order;
import com.ecom.order.entity.OrderItem;
import com.ecom.order.entity.OrderStatus;
import com.ecom.order.exception.ApiException;
import com.ecom.order.mapper.OrderMapper;
import com.ecom.order.repository.CartItemRepository;
import com.ecom.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Converts the user's cart into an order:
     * 1. reserve stock in product-service for each line (atomic, never oversells)
     * 2. save the order and empty the cart
     * 3. publish OrderCreatedEvent (sent to RabbitMQ after the DB commit)
     * If anything fails, stock that was already reserved is released again (compensation).
     */
    @Transactional
    public OrderResponse placeOrder(Long userId) {
        UserDto user = userClient.getUser(userId);
        List<CartItem> cart = cartItemRepository.findByUserId(userId);
        if (cart.isEmpty()) {
            throw ApiException.badRequest("Cart is empty");
        }

        List<CartItem> reserved = new ArrayList<>();
        try {
            Order order = new Order();
            order.setUserId(userId);
            order.setStatus(OrderStatus.CONFIRMED);

            BigDecimal total = BigDecimal.ZERO;
            for (CartItem cartItem : cart) {
                ProductDto product = productClient.getProduct(cartItem.getProductId());
                productClient.reserveStock(cartItem.getProductId(), cartItem.getQuantity());
                reserved.add(cartItem);

                OrderItem item = new OrderItem();
                item.setOrder(order);
                item.setProductId(product.id());
                item.setProductName(product.name());
                item.setQuantity(cartItem.getQuantity());
                item.setPrice(product.price());
                order.getItems().add(item);

                total = total.add(product.price().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            }
            order.setTotalAmount(total);

            Order saved = orderRepository.saveAndFlush(order);
            cartItemRepository.deleteByUserId(userId);
            eventPublisher.publishEvent(OrderMapper.toEvent(saved, user));
            return OrderMapper.toResponse(saved);
        } catch (RuntimeException ex) {
            releaseReserved(reserved);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        return OrderMapper.toResponse(findOwnedOrder(userId, orderId));
    }

    @Transactional
    public OrderResponse cancel(Long userId, Long orderId) {
        Order order = findOwnedOrder(userId, orderId);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw ApiException.conflict("Order " + orderId + " is already " + order.getStatus());
        }
        for (OrderItem item : order.getItems()) {
            productClient.releaseStock(item.getProductId(), item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return OrderMapper.toResponse(orderRepository.save(order));
    }

    private Order findOwnedOrder(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ApiException.notFound("Order not found: " + orderId));
    }

    private void releaseReserved(List<CartItem> reserved) {
        for (CartItem item : reserved) {
            try {
                productClient.releaseStock(item.getProductId(), item.getQuantity());
            } catch (Exception releaseError) {
                // Best effort. A real system would persist this and retry (saga / outbox).
                log.error("Could not release {} units of product {}", item.getQuantity(), item.getProductId(), releaseError);
            }
        }
    }
}
