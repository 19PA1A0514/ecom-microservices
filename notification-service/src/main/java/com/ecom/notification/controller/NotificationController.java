package com.ecom.notification.controller;

import com.ecom.notification.entity.Notification;
import com.ecom.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<Notification> latest() {
        return notificationService.latest();
    }

    @GetMapping("/user/{userId}")
    public List<Notification> forUser(@PathVariable Long userId) {
        return notificationService.forUser(userId);
    }
}
