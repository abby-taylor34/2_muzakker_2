package com.mimicry.Notifications;

import com.mimicry.Notifications.Notifications;
import com.mimicry.Notifications.NotificationsType;
import com.mimicry.Notifications.UserNotifications;

import java.util.Date;

public class NotificationDTO {
    private Long id;
    private String fromUsername;
    private String toUsername;
    private String message;
    private boolean isRead;
    private Date timestamp;
    private NotificationsType type;
    private Long userNotificationsId; // only store ID to avoid lazy loading

    // Default constructor
    public NotificationDTO() {}

    // Constructor from entity
    public static NotificationDTO fromEntity(Notifications notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setFromUsername(notification.getFromUsername());
        dto.setToUsername(notification.getToUsername());
        dto.setMessage(notification.getMessage());
        dto.setRead(notification.isRead());
        dto.setTimestamp(notification.getTimestamp());
        dto.setType(notification.getType());
        UserNotifications container = notification.getUserNotifications();
        if (container != null) {
            dto.setUserNotificationsId(container.getId());
        }
        return dto;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFromUsername() { return fromUsername; }
    public void setFromUsername(String fromUsername) { this.fromUsername = fromUsername; }

    public String getToUsername() { return toUsername; }
    public void setToUsername(String toUsername) { this.toUsername = toUsername; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public NotificationsType getType() { return type; }
    public void setType(NotificationsType type) { this.type = type; }

    public Long getUserNotificationsId() { return userNotificationsId; }
    public void setUserNotificationsId(Long userNotificationsId) { this.userNotificationsId = userNotificationsId; }
}

