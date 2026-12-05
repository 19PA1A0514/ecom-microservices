package com.ecom.notification.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * This service's own copy of the message contract published by order-service.
 * Each service owns its copy so they can be deployed independently
 * (unknown JSON fields are ignored, so the producer can add fields safely).
 */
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
