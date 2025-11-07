package com.mimicry.Notifications;

import com.mimicry.Notifications.UserNotifications;

import java.util.List;
import java.util.stream.Collectors;

public class UserNotificationsDTO {
    private Long id;
    private Long profileId;
    private String toUsername;
    private List<NotificationDTO> notifications;

    public UserNotificationsDTO() {}

    // Map from entity
    public static UserNotificationsDTO fromEntity(UserNotifications container) {
        UserNotificationsDTO dto = new UserNotificationsDTO();
        dto.setId(container.getId());
        dto.setProfileId(container.getProfileId());
        dto.setToUsername(container.getToUsername());
        if (container.getUserNotifications() != null) {
            dto.setNotifications(
                    container.getUserNotifications()
                            .stream()
                            .map(NotificationDTO::fromEntity)
                            .collect(Collectors.toList())
            );
        }
        return dto;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getToUsername() { return toUsername; }
    public void setToUsername(String toUsername) { this.toUsername = toUsername; }

    public List<NotificationDTO> getNotifications() { return notifications; }
    public void setNotifications(List<NotificationDTO> notifications) { this.notifications = notifications; }
}

