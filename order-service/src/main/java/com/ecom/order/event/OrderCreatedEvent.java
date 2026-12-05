package com.ecom.order.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Message contract published to RabbitMQ (routing key "order.created"). */
public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        List<Item> items,
        Instant createdAt) {

    public record Item(Long productId, String productName, int quantity, BigDecimal price) {
    }
}
