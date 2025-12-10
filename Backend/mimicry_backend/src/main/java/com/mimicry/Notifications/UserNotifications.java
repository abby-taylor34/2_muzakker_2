package com.mimicry.Notifications;

import com.mimicry.Profile.Profile;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * UserNotifications creates the general structure for a UserNotifications object which contains
 * the id of the object, the toUsername, the profile, and a personal list of notifications.
 *
 * UserNotifications is primarily used for deleting and storing personal notifications.
 */
@Entity
@Table(name = "UserNotifications")
public class UserNotifications {
    /*
    Create the needed generated Id via the server specifications
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    /*
    Create the toUsername and it must exist within the repository
     */
    @Column(unique = true, nullable = false)
    String toUsername;
    /*
    Profile for thr specific user is a foreign key back to the Profile objects
    within our backend code. See as Profile profile_id -> Profile id.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "profile_id", referencedColumnName = "id")
    private Profile profile;
    /*
    The List of Notifications that is the specific user list. There is a singular UserNotifications
    list for the many Notifications objects. This is NOT a foreign key due to the implement errors
    it would cause to join since it is a List and that is not allowed as a column in SQL.
     */
    @OneToMany(mappedBy = "userNotifications", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notifications> notifications = new ArrayList<>();

    /*
    Arguments constructor which creates the UserNotifications object via the users specific
    Profile object. This makes it so we can assign the Profile their specific UserNotifications
    for displaying and deleting specific notifications
     */
    public UserNotifications(Profile profile) {
        this.profile = profile;
    }

    /*
    No arguments constructor.
     */
    public UserNotifications() {}

    /**
     * Various getters and setters for UserNotifications
     */
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getToUsername() {
        return toUsername;
    }
    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
    public List<Notifications> getUserNotifications() {
        return notifications;
    }
    public void setUserNotifications(List<Notifications> userNotifications) {
        this.notifications = userNotifications;
    }
    public Long getProfileId() {
        return profile.getId();
    }

    public void setProfile(Profile toProfile1) {
        this.profile = toProfile1;
    }

    public Profile getProfile() {
        return profile;
    }
}

