package com.ecom.order.mapper;

import com.ecom.order.dto.OrderItemResponse;
import com.ecom.order.dto.OrderResponse;
import com.ecom.order.dto.UserDto;
import com.ecom.order.entity.Order;
import com.ecom.order.event.OrderCreatedEvent;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order o) {
        return new OrderResponse(
                o.getId(), o.getUserId(), o.getStatus(), o.getTotalAmount(), o.getCreatedAt(),
                o.getItems().stream()
                        .map(i -> new OrderItemResponse(i.getProductId(), i.getProductName(), i.getQuantity(), i.getPrice()))
                        .toList());
    }

    public static OrderCreatedEvent toEvent(Order o, UserDto user) {
        return new OrderCreatedEvent(
                o.getId(), o.getUserId(), user.fullName(), user.email(), o.getTotalAmount(),
                o.getItems().stream()
                        .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getProductName(), i.getQuantity(), i.getPrice()))
                        .toList(),
                o.getCreatedAt());
    }
}
