
package com.hirehub.hirehub_backend.notification.entity;

import java.time.LocalDateTime;

import com.hirehub.hirehub_backend.user.entity.User;

import jakarta.persistence.*;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User who receives this notification.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Short notification heading.
    @Column(nullable = false, length = 150)
    private String title;

    // Detailed notification message.
    @Column(nullable = false, length = 500)
    private String message;

    // Example: APPLICATION_STATUS, NEW_APPLICATION.
    @Column(length = 50)
    private String type;

 // MODIFIED: Use is_read because READ is a reserved keyword in MySQL.
    @Column(name = "is_read", nullable = false)
    private boolean read = false;
    
    // Notification creation time.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
