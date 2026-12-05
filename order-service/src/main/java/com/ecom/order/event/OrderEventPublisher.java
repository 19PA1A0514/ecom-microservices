package com.ecom.order.event;

import com.ecom.order.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Publishes to RabbitMQ only AFTER the database transaction commits, so consumers never
 * hear about an order that was rolled back.
 * (Production hardening: the transactional outbox pattern - see README.)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ORDER_CREATED_KEY, event);
            log.info("Published OrderCreatedEvent for order {}", event.orderId());
        } catch (Exception ex) {
            // The order is already committed; do not fail the HTTP request because of messaging.
            log.error("Failed to publish OrderCreatedEvent for order {}", event.orderId(), ex);
        }
    }
}
