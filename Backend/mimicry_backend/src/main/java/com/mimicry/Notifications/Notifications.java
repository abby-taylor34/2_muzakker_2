package com.mimicry.Notifications;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @Author: Abby Taylor
 * @Date: 10/29/2025 (imported from the Notifications websocket experiment)
 * This class creates the general structure for the Notifications class.
 *
 * The Notification objects are connected to a database at the moment. I use a dummy database, as outlined in the
 * application.properties file so please make your own dummy database.
 */
@Entity
@Table(name = "Notifications")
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
     * The message in which the person sends. You will see eventually that friend request, accepts, and rejects do not require
     * a message in index.html.
     * MY THOUGHTS: each notification "type" (see NotificationType file) will have it's own generic message BESIDES
     * broadcast since that is a message made by the person sending it. The backend system will check the type and
     * extract the generic message in some means.
     */
    @Column
    private String message;
    /**
     * The sender's username. For anything dealing with friends, it is included in a way to let the person receieving
     * the message to know who the notification is from.
     */
    @Column
    private String fromUsername;
    /**
     * The receievers username. WE ARE GOING TO ATTEMPT TO GET IT FROM THE PROFILE IN USER NOTIFICATIONS
     */
//    @Column
//    private String toUsername;
    /**
     * The current time in which the notification is sent.
     * I originally needed to switch from the LocalDateTime() class to the Date() class due to some weird
     * authentification stuff I was trying to do. I am unsure if that can be swapped back or not, but more
     * to come.
     */
    @Column
    private Date timestamp;
    /**
     * For the NotificationType, we have FRIEND_REQUEST, FRIEND_ACCEPT, FRIEND_REJECT, ADMIN_BROADCAST.
     * More can be added for general types as well if we continue to develop Notifications in different ways.
     */
    @Enumerated(EnumType.STRING)
    private NotificationsType type;

    /**
     * For the boolean sent, it tracks if the user has recieved the labeled notification while they are
     * LOGGED IN. This is used for the implementation of pastNotifications which will track any notification
     * recieved when not logged in and display them when the user returns.
     */
    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "to_username", nullable = false)
    private String toUsername;

    //creates many to one relation with user notifications since List is not a proper column
    @ManyToOne(fetch = FetchType.EAGER)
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
    public Notifications(String message, String fromUsername, Date timestamp, NotificationsType type, boolean read) {
        this.message = message;
        this.fromUsername = fromUsername;
        this.timestamp = timestamp;
        this.type = type;
        this.read = read;
    }

    public Notifications() {}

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
        return userNotifications != null && userNotifications.getProfile() != null
                ? userNotifications.getProfile().getPlayer().getUsername()
                : toUsername;
    }

    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
}

