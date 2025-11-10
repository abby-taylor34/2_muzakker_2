package com.mimicry.Notifications;

import java.util.Date;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * NotificationDTO makes it so the Notifications objects are all loaded and ready to go before any type
 * of parsing and manipulation. This makes it so no proxy errors are seen.
 */
public class NotificationDTO {
    /*
    Everything follows the same structure of a Notifications object
     */
    private Long id;
    private String fromUsername;
    private String toUsername;
    private String message;
    private boolean isRead;
    private Date timestamp;
    private NotificationsType type;
    /*
    Storing and utilizing the fromId to toId for Friends functioning in the frontend.
     */
    private Long fromId;
    private Long toId;
    /*
    Storing the UserNotifications id allows for lazy loading so nothing get's lost.
     */
    private Long userNotificationsId;

    //default constructor
    public NotificationDTO() {}

    /*
    Constructor from the entity. This takes a Notifications object and creates a DTO object
    from the given information. It also finds the UserNotifications container for the user
    and then makes sure it exists.
     */
    public static NotificationDTO fromEntity(Notifications notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setFromUsername(notification.getFromUsername());
        dto.setToUsername(notification.getToUsername());
        dto.setMessage(notification.getMessage());
        dto.setRead(notification.isRead());
        dto.setTimestamp(notification.getTimestamp());
        dto.setType(notification.getType());
        dto.setFromId(notification.getFromUserId());
        dto.setToId(notification.getToUserId());
        UserNotifications container = notification.getUserNotifications();
        if (container != null) {
            dto.setUserNotificationsId(container.getId());
        }
        return dto;
    }

    /*
    Various getters and setters
     */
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
    public Long getFromId() { return fromId; }
    public void setFromId(Long fromId) { this.fromId = fromId; }
    public Long getToId() { return toId; }
    public void setToId(Long toId) { this.toId = toId; }
}

