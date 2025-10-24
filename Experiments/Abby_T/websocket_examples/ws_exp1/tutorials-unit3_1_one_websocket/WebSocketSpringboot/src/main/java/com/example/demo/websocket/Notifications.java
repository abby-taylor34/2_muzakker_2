package com.example.demo.websocket;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;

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
    @Column
    private Date timestamp;
    @Enumerated(EnumType.STRING)
    private NotificationType type;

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
    public Notifications(String message, String fromUsername, String toUsername, Date timestamp, NotificationType type) {
        this.message = message;
        this.fromUsername = fromUsername;
        this.toUsername = toUsername;
        this.timestamp = timestamp;
        this.type = type;
    }

    public Notifications() {}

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
    public Date getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    public NotificationType getType() {
        return type;
    }
    public void setType(NotificationType type) {
        this.type = type;
    }
}
