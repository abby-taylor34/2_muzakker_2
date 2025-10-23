package com.example.demo.websocket;

import jakarta.persistence.*;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Notifications")
public class Notifications {

    @Column
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String message;
    @Column
    private String fromUsername;
    @Column
    private String toUsername;
    /**
    For the saved notification implementation for the Profile eventually
     **/
    private boolean taggedNotification;
    @Column
    private LocalDateTime timestamp;

    private boolean sent;

    /**
     *
     * These would become a column that perhaps is within the Profile later, but for now I will implement
     * it as a method and such.
     * For the notifications, it would be the current list of notifications and the user would be able to
     * perhaps press a clear button and delete them off the log.
     * The tagged notifications would be if someone saved a notification or flagged it to keep it permenantley.
     *
     */
    private List<String> notifications = new ArrayList<>();
    private List<String> taggedNotifications = new ArrayList<>();

    /**
     * The constructor for a new Notification in the table and for the users.
     * The fromUsername will be the user sending the notification in a form of a message and it attaches
     * a time and date from when it was sent.
     *
     * @param message
     * @param fromUsername
     * @param toUsername
     * @param timestamp
     */
    public Notifications(String message, String fromUsername, String toUsername, LocalDateTime timestamp) {
        this.message = message;
        this.fromUsername = fromUsername;
        this.toUsername = toUsername;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getFromUsername() {
        return fromUsername;
    }
    public void setFromUsername(String fromUsername) {
        this.fromUsername = fromUsername;
    }
    public String getToUsername() {
        return toUsername;
    }
    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
    public boolean isTaggedNotification() {
        return taggedNotification;
    }
    public void setTaggedNotification(boolean taggedNotification) {
        this.taggedNotification = taggedNotification;
    }
    public void setSent(boolean b) {
        this.sent = b;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    public boolean isSent() {
        return sent;
    }
}
