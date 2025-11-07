package com.mimicry.Notifications;

import com.mimicry.Profile.Profile;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 *
 */
@Entity
@Table(name = "UserNotifications")
public class UserNotifications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String toUsername;

    // --- Foreign key to Profile ---
    @ManyToOne(optional = false)
    @JoinColumn(name = "profile_id", referencedColumnName = "id")
    private Profile profile;

    @OneToMany(mappedBy = "userNotifications", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notifications> notifications = new ArrayList<>();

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

}

