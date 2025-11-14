package com.mimicry.Notifications;

import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import com.mimicry.User.User;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 * This class creates the general structure for the Notifications class.
 *
 * The Notification objects are connected to a database at the moment. I am using the notifications_websocket DB
 * on our SQL server.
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
     * The message in which the person sends. Anything involving friend functioning has generic messages whereas
     * if the User is an Admin type, they can send custom messages via a textbox. Anything from the server is a
     * pre-determined format message.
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
     * The receievers username.
     */
    @Column
    private String toUsername;
    /**
     * The current time in which the notification is sent.
     */
    @Column
    private Date timestamp;
    /**
     * For the NotificationType, we have FRIEND_REQUEST, FRIEND_ACCEPT, FRIEND_REJECT, ADMIN_BROADCAST, SERVER_MESSAGE.
     * More can be added for general types as well if we continue to develop Notifications in different ways.
     */
    @Enumerated(EnumType.STRING)
    private NotificationsType type;
    /**
     * For the boolean read, it tracks if the user has recieved the labeled notification while they are
     * LOGGED IN. This is used for the implementation of pastNotifications which will track any notification
     * recieved when not logged in and display them when the user returns.
     */
    @Column(name = "is_read", nullable = false)
    private boolean read;
    /**
     * To make a unique Notifications list so users can delete and clear their own personal Notifications without
     * affecting the public read of the notifications object. Making the fetch type as EAGER helps load everything
     * within the system in due time so nothing contains a proxy error.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_notifications_id", referencedColumnName = "id")
    private UserNotifications userNotifications;
    /**
     * We are now storing the fromUserId and the toUserId. This is mainly empty until OnMessage functioning.
     * These slots are nullable due to the server messaging as well as the broadcasting functions.
     * For Friends functioning, these Id's come in handy for making sure the Friends process executes how it
     * should since it requires Id's, not usernames.
     */
    @Column(name = "from_user_id")
    private Long fromUserId;
    @Column(name = "to_user_id")
    private Long toUserId;

    /**
     * The constructor for a new Notification in the table and for the users.
     *
     * The JSON format is as follows:
     * {
     *     "message" : String message,
     *     "fromUsername" : String username,
     *     "toUsername" : String username,
     *     "timestamp" : Date object (can be new or can be preset),
     *     "type" : NotificationsType type,
     *     "read" : boolean read (always false unless if the user is online),
     *     "fromId" : Long Id,
     *     "toId" : Long Id
     * }
     *
     * @param message
     * @param fromUsername
     * @param toUsername
     * @param timestamp
     */
    public Notifications(String message, String fromUsername, String toUsername, Date timestamp, NotificationsType type, boolean read, Long toId, Long fromId) {
        this.message = message;
        this.fromUsername = fromUsername;
        this.toUsername = toUsername;
        this.timestamp = timestamp;
        this.type = type;
        this.read = read;
        this.fromUserId = fromId;
        this.toUserId = toId;
    }

    /**
     * No arguments constructor
     */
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
    public NotificationsType getType() {
        return type;
    }
    public void setType(NotificationsType type) {
        this.type = type;
    }
    public boolean isRead() {
        return read;
    }
    public void setRead(boolean read) {
        this.read = read;
    }
    public UserNotifications getUserNotifications() {
        return userNotifications;
    }
    public void setUserNotifications(UserNotifications userNotifications) {
        this.userNotifications = userNotifications;
    }
    public Long getFromUserId() {
        return fromUserId;
    }
    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }
    public Long getToUserId() {
        return toUserId;
    }
    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }
}

