
package com.hirehub.hirehub_backend.notification.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirehub.hirehub_backend.notification.entity.Notification;
import com.hirehub.hirehub_backend.user.entity.User;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Find all notifications belonging to a user.
    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    // Find one notification belonging to a particular user.
    Optional<Notification> findByIdAndUserId(Long id, Long userId);

    // Count unread notifications for a user.
    long countByUserAndReadFalse(User user);
    
 // Admin: Find all notifications, newest first.
    List<Notification> findAllByOrderByCreatedAtDesc();

    // Admin: Find notifications belonging to a specific user.
    List<Notification> findByUserId(Long userId);

    // Admin: Find unread notifications.
    List<Notification> findByReadFalse();
}
