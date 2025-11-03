package com.mimicry.Notifications;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mimicry.Profile.Profile;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version finished)
 *
 * UserNotifications provides the specific implements for a specific users notifications list.
 * This makes it easier for clearing notifications, finding notifications, etc.
 */
@Entity
@Table(name = "user_notifications")
@Getter
@Setter
public class UserNotifications {
    /**
     * Creates the server's necessary id implement. Incremented by one per UserNotification object
     * made. This is a unique value
     */
    @Column
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    /**
     * Join the profile user id with the profile object in the UserNotifications table.
     * This is a one-to-one relation since only one Profile has a specific UserNotification instance.
     */
    @OneToOne
    @JoinColumn(name = "profile_id",  nullable = false, unique = true)
    private Profile profile;

    /**
     * This notifications list creates a one-to-many relation so many Notifications objects can be saved
     * to one list in a UserNotifications object. The cascade involves ensures that the notifications are
     * saved/removed with the parent when deleted from UserNotifications.
     */
    @OneToMany(mappedBy = "userNotifications", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Notifications> notifications = new ArrayList<>();

    /**
     * Create a column for the toUsername for simple checks and balances.
     * This is truly not used within the actual infrastructure, just for repository functions.
     */
    @Column(name = "to_username", nullable = false)
    private String toUsername;

    public UserNotifications(Profile profile) {
        this.profile = profile;
        this.toUsername = profile.getPlayer().getUsername();

    }

    public UserNotifications() {}

    /**
     * Various getters and setters for all fields
     */
    public String getToUsername() {
        return toUsername;
    }
    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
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


    /*
     Helper method to clearNotifications found in the UserNotifications list specific to a user.
     Remove the notification is it is a private notification, and then mark any broadcast as true.
     */
    public void clearNotifications() {
        //create a list of all notifications that are to be removed
        List<Notifications> toRemove = new ArrayList<>();
        //for each notification in the actual notifications object defined before
        for (Notifications n : notifications){
            //if the type is a broadcast, make it as read
            if (n.getType() == NotificationsType.ADMIN_BROADCAST){
                n.setRead(true);
            } else if (!n.isRead()){ //if the notification is unread, therefore it is private since we marked all broadcasts read
                //add the private notification to the removal list
                toRemove.add(n);
            }
        }
        //remove all notifications in the list
        notifications.removeAll(toRemove);
    }
}

