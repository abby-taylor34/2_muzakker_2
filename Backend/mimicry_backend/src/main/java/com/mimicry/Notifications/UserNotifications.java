package com.mimicry.Notifications;

import com.mimicry.Profile.Profile;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "UserNotifications")
public class UserNotifications {

    @Column
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @OneToOne
    @JoinColumn(name = "profile_id",  nullable = false, unique = true)
    private Profile profile;

    /*
    Creates a one-to-many relation between the Notifications and the UserNotifications for the list implement
    The cascade ensures that notifications are saved/removed with the parent when deleted from UserNotifications
     */
    @OneToMany(mappedBy = "userNotifications", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Notifications> notifications;

    public UserNotifications(Profile profile) {
        this.profile = profile;
    }

    public UserNotifications() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Profile getProfile() {
        return profile;
    }
    public void setProfile(Profile profile) {
        this.profile = profile;
    }
    public List<Notifications> getNotifications() {
        return notifications;
    }
    public void setNotifications(List<Notifications> notifications) {
        this.notifications = notifications;
    }

    public void getProfileUsername(Profile profile){
        profile.getPlayer().getUsername();
    }

    public void getUserType(Profile profile){
        profile.getPlayer().getType();
    }

    /**
     * Helper method to add a notification
     */
    public void addNotification(Notifications notification) {
        notifications.add(notification);
        notification.setUserNotifications(this);
    }

    /**
     * Helper method to remove a notification
     */
    public void removeNotification(Notifications notification) {
        notifications.remove(notification);
        notification.setUserNotifications(null);
    }

    public void clearNotifications() {
        notifications.removeIf(n -> !n.isRead() && n.getType() != NotificationsType.ADMIN_BROADCAST);

        notifications.stream().filter(n -> n.getType() == NotificationsType.ADMIN_BROADCAST).forEach(n -> n.setRead(true));
    }
}

