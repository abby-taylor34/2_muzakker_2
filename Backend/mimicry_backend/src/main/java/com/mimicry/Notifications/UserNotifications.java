package com.mimicry.Notifications;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;

import java.util.List;

@Entity
@Table(name = "UserNotifications")
public class UserNotifications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String toUsername;

    @Column
    List<Notifications> userNotifications;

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

