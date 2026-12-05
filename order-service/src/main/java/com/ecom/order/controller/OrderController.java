package com.ecom.order.controller;

import com.ecom.order.dto.OrderResponse;
import com.ecom.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestHeader("X-User-ID") Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(userId));
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(@RequestHeader("X-User-ID") Long userId) {
        return orderService.getOrders(userId);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@RequestHeader("X-User-ID") Long userId, @PathVariable Long orderId) {
        return orderService.getOrder(userId, orderId);
    }

    @PutMapping("/{orderId}/cancel")
    public OrderResponse cancel(@RequestHeader("X-User-ID") Long userId, @PathVariable Long orderId) {
        return orderService.cancel(userId, orderId);
    }
}
