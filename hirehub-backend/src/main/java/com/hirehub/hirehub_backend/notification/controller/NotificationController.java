
package com.hirehub.hirehub_backend.notification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hirehub.hirehub_backend.notification.dto.NotificationResponse;
import com.hirehub.hirehub_backend.notification.service.NotificationService;


@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications of the logged-in user.
    @GetMapping("/my")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications() {

        return ResponseEntity.ok(
                notificationService.getMyNotifications());
    }

    // Get the unread notification count.
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {

        return ResponseEntity.ok(
                notificationService.getUnreadCount());
    }

    // Mark one notification as read.
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long notificationId) {

        notificationService.markAsRead(notificationId);

        return ResponseEntity.noContent().build();
    }

    // Mark all notifications as read.
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {

        notificationService.markAllAsRead();

        return ResponseEntity.noContent().build();
    }
    
 // TEST API: Creates a notification for the currently logged-in user.
 // Purpose: Allows us to test notification listing and read-status APIs.
 @PostMapping("/test")
 public ResponseEntity<String> createTestNotification() {

     notificationService.createNotification(
         notificationService.getCurrentUser(), // Current logged-in user
         "Test Notification",
         "Your notification module is working successfully.",
         "SYSTEM"
     );

     return ResponseEntity.status(HttpStatus.CREATED)
             .body("Test notification created successfully");
 }
}
