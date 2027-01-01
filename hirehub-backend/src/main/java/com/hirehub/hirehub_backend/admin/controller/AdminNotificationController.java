
package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.notification.dto.NotificationResponse;
import com.hirehub.hirehub_backend.notification.service.NotificationService;

@RestController
@RequestMapping("/api/v1/admin/notifications")

// Only ADMIN users can access these endpoints.
@PreAuthorize("hasRole('ADMIN')")
public class AdminNotificationController {

    private final NotificationService notificationService;

    // Constructor injection.
    public AdminNotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ADMIN: View all notifications.
    @GetMapping
    public List<NotificationResponse> getAllNotifications() {
        return notificationService.getAllNotificationsForAdmin();
    }

    // ADMIN: View notifications belonging to a particular user.
    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getNotificationsByUser(
            @PathVariable Long userId) {
        return notificationService.getNotificationsByUserForAdmin(userId);
    }

    // ADMIN: View all unread notifications.
    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications() {
        return notificationService.getUnreadNotificationsForAdmin();
    }
}
