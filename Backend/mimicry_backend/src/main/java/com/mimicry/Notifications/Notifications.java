package com.mimicry.Notifications;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025 (version 1 finished)
 * This class creates the general structure for the Notifications class.
 *
 * Each Notifications object is connected to a dummy DB in our server for testing purposes.
 * This table is connected to the UserNotifications table in a Many-To-One relation in the
 * UserNotifications id.
 */
@Entity
@Table(name = "Notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notifications {
    /**
     * The required unique object Id the system can pull from for fetching and creating.
     * This is a column in the database.
     */
    @Column
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * This is the specific message each Notifications object contains.
     * For broadcast ONLY can a user input a message. For every other type such as
     * Friends request, Friends accept, and Friends reject, the messages are already
     * pre-determined by the system.
     *
     * Anything involving the notifications clear type and the server message type
     * have predetermined messages as well.
     */
    @Column
    private String message;

    /**
     * The sender's username. For anything dealing with friends, it is included in a way to let the person recieving
     * the message to know who the notification is from.
     */
    @Column
    private String fromUsername;

    /**
     * The current time and data the Notifications object is sent to the system/users.
     * This is continued throughout the system and stays the same for each Notifications object.
     */
    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    /**
     * For the NotificationType, we have FRIEND_REQUEST, FRIEND_ACCEPT, FRIEND_REJECT, ADMIN_BROADCAST, SERVER_MESSAGE,
     * and CLEAR_NOTIFICATIONS.
     *
     * More can be added for general types as well if we continue to develop Notifications in different ways.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationsType type;

    /**
     * For the boolean sent, it tracks if the user has read the notification while LOGGED IN.
     *
     * If a user is logged out, the notification will be saved in their UserNotifications which
     * will repopulate in the user's console when they login again. The user will then see it, marking
     * it as read or clear it which also marks any notification involved as read.
     */
    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    /**
     * The toUsername is the user who gets the notification.
     */
    @Column(name = "to_username", nullable = false)
    private String toUsername;

    /**
     * Since a list is not a proper column, it cannot be stored in a SQL DB.
     * Therefore, the List of UserNotifications is a instance that is a Many-To-One relation
     * with the notification id. This creates a UserNotifications instance that stores all
     * the notifications associated with the user that can then turn into a List of UserNotifications.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_notifications_id", nullable = false)
    @JsonBackReference
    private UserNotifications userNotifications;

    /**
     * The constructor for a new Notification in the table and for the users.
     *
     * @param message
     * @param fromUsername
     * @param timestamp
     */
    public Notifications(String message, String fromUsername, String toUsername, Date timestamp, NotificationsType type, boolean read) {
        this.message = message;
        this.fromUsername = fromUsername;
        this.toUsername = toUsername;
        this.timestamp = timestamp;
        this.type = type;
        this.read = read;
    }

    /**
     * Various getters and setters for the Notifications object
     */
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
    public Date getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    public NotificationsType getType() {
        return type;
    }
    public void setType(NotificationsType type) {
        this.type = type;
    }
    public boolean isRead() {
        return read;
    }
    public void setRead(boolean seen) {
        this.read = seen;
    }
    public UserNotifications getUserNotifications() { return userNotifications; }
    public void setUserNotifications(UserNotifications userNotifications) {
        this.userNotifications = userNotifications;
    }
    public String getToUsername() {
        return toUsername;
    }
    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
}

