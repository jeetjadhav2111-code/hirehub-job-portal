
package com.hirehub.hirehub_backend.notification.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.notification.dto.NotificationResponse;
import com.hirehub.hirehub_backend.notification.entity.Notification;
import com.hirehub.hirehub_backend.notification.repository.NotificationRepository;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;
import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Get the currently authenticated user.
    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // Create a notification for a specific user.
    @Transactional
    public void createNotification(
            User user,
            String title,
            String message,
            String type) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    // Get all notifications of the logged-in user.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {

        User user = getCurrentUser();

        return notificationRepository
                .findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Count unread notifications.
    @Transactional(readOnly = true)
    public long getUnreadCount() {

        User user = getCurrentUser();

        return notificationRepository.countByUserAndReadFalse(user);
    }

    // Mark one notification as read.
    @Transactional
    public void markAsRead(Long notificationId) {

        User user = getCurrentUser();

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found"));

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    // Mark all notifications as read.
    @Transactional
    public void markAllAsRead() {

        User user = getCurrentUser();

        List<Notification> notifications =
                notificationRepository.findByUserOrderByCreatedAtDesc(user);

        notifications.forEach(notification ->
                notification.setRead(true));

        notificationRepository.saveAll(notifications);
    }
    
    
    
    
 // ADMIN: Get all notifications, newest first.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotificationsForAdmin() {

        return notificationRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Get notifications belonging to a specific user.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByUserForAdmin(
            Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }

        return notificationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Get all unread notifications.
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotificationsForAdmin() {

        return notificationRepository.findByReadFalse()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    

    // Convert entity into response DTO.
    private NotificationResponse mapToResponse(Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
