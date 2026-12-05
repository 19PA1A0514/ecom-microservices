package com.ecom.notification.repository;

import com.ecom.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByOrderId(Long orderId);

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findTop50ByOrderByCreatedAtDesc();
}
