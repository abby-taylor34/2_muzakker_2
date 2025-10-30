package com.mimicry.Notifications;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "UserNotifications")
public class UserNotifications {

    @Column
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String toUsername;

    /*
    Creates a one-to-many relation between the Notifications and the UserNotifications for the list implement
    The cascade ensures that notifications are saved/removed with the parent when deleted from UserNotifications
     */
    @OneToMany(mappedBy = "userNotifications", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Notifications> userNotifications;

    public UserNotifications(String toUsername, List<Notifications> userNotifications) {
        this.toUsername = toUsername;
        this.userNotifications = userNotifications;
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
        return userNotifications;
    }
    public void setUserNotifications(List<Notifications> userNotifications) {
        this.userNotifications = userNotifications;
    }
}

