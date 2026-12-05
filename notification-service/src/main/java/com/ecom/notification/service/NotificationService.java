package com.ecom.notification.service;

import com.ecom.notification.entity.Notification;
import com.ecom.notification.event.OrderCreatedEvent;
import com.ecom.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repository;

    /** Idempotent: handling the same order event twice creates only one notification. */
    public void handleOrderCreated(OrderCreatedEvent event) {
        if (repository.existsByOrderId(event.orderId())) {
            log.info("Order {} already notified, skipping duplicate message", event.orderId());
            return;
        }

        Notification notification = new Notification();
        notification.setOrderId(event.orderId());
        notification.setUserId(event.userId());
        notification.setRecipientEmail(event.customerEmail());
        notification.setSubject("Order #" + event.orderId() + " confirmed");
        notification.setMessage("Hi " + event.customerName() + ", your order #" + event.orderId()
                + " with " + event.items().size() + " item(s) totalling " + event.totalAmount()
                + " has been confirmed. Thank you for shopping with us!");

        try {
            repository.save(notification);
        } catch (DataIntegrityViolationException duplicate) {
            // two consumers raced on the same order: the unique constraint protects us
            log.info("Order {} was notified concurrently, ignoring", event.orderId());
            return;
        }

        // Simulated email delivery. Swap this log line for JavaMailSender / SES / SendGrid.
        log.info("EMAIL to {} | {} | {}", notification.getRecipientEmail(),
                notification.getSubject(), notification.getMessage());
    }

    public List<Notification> latest() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public List<Notification> forUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
