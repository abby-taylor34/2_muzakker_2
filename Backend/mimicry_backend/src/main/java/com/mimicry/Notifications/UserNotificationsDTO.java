package com.mimicry.Notifications;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * UserNotificationsDTO is used to make sure the UserNotifications object is fully available before
 * being fetches or manipulated within the system. This makes it so we avoid any proxy errors.
 *
 * This is currently not being used but it can be used in the need based situation that we
 * need to contain and initiate a UserNotifications due to latenceny issues.
 */
public class UserNotificationsDTO {
    /*
    Create the same fields as the UserNotifications object
     */
    private Long id;
    private Long profileId;
    private String toUsername;
    private List<NotificationDTO> notifications;

    /*
    No arguments constructor
     */
    public UserNotificationsDTO() {}

    /*
    Map the UserNotificationsDTO object from the entity which is the UserNotifications object.
    We make a new DTO and take in all parameters and objects via the container information given.
     */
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

    /*
    Various getters and setters for UserNotificationsDTO objects
     */
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getToUsername() { return toUsername; }
    public void setToUsername(String toUsername) { this.toUsername = toUsername; }

    public List<NotificationDTO> getNotifications() { return notifications; }
    public void setNotifications(List<NotificationDTO> notifications) { this.notifications = notifications; }
}

