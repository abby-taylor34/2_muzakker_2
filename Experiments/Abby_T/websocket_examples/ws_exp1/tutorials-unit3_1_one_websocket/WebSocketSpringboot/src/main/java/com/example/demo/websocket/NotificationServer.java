package com.example.demo.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: Abby Taylor
 * @Date: 10/26/2025
 *
 * In NotificationServer you will find the general groundwork for a simple version of Notifications implement.
 *
 * Currently there is no security or authentification service since it was getting a tad complex. I think this is
 * something we will need to attempt to implement in the future.
 *
 * To run this application, please "mvn clean install"-ation in the terminal and then run the NotificationsApplication.java
 * file. You should see that the server is running in the logs. Then, the index.html file is STATIC, meaning you CAN
 * access it in the browser right now. Use http://localhost:8080/index.html to access!
 *
 * In index.html, you will enter a username and then if it connects properly, a dropdown will come with a recipient username
 * and a message box. You can also select the type of notification (we will implement types for the buttons a user presses) and
 * then it will send the message how you want it. Messages for any friend type notification DO NOT require a message, but do require
 * a user to send them too. Admin broadcasts DO require a message but don't require a user to send it too.
 */
@ServerEndpoint("/notifications/{username}")
@Component
public class NotificationServer {
    /**
     * These Hashtable's map the username to a session and vice versa. This is so we know they exist
     * in the server. I think this can become a authentification service eventually(?)
     */
    private static Map<String, Session> usernameSessionMap= new Hashtable<>();
    private static Map<Session, String> sessionUsernameMap= new Hashtable<>();

    /**
     * Logger is the way our console continues to output certain logs such as if a user connected,
     * notifications being sent, messages, etc.
     */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /**
     * The direct connect to a dummy database I made.
     */
    private static NotificationsRepository notificationsRepository;
    @Autowired
    public void setNotificationsRepository(NotificationsRepository repo) {
        NotificationServer.notificationsRepository = repo;
    }

    /**
     * This method is called when a new WebSocket connection is established.
     *
     * TAKEN FROM THE CHATSERVER TUTORIAL
     *
     * @param session represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {

        // server side log
        log.info("[onOpen] " + username);

        // Handle the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }
        else {
            // map current session with username
            sessionUsernameMap.put(session, username);

            // map current username with session
            usernameSessionMap.put(username, session);

            // Send welcome message as a generic server notification
            Notifications welcome1 = new Notifications();
            welcome1.setType(NotificationType.SERVER_MESSAGE);
            welcome1.setToUsername(username);
            welcome1.setMessage("Welcome to the notification server, " + username);
            sendMessageToPArticularUser(username, welcome1);

            Notifications welcome2 = new Notifications();
            welcome2.setType(NotificationType.SERVER_MESSAGE);
            welcome2.setToUsername(username);
            welcome2.setMessage("Let's see if you have any messages from while you were gone!");
            sendMessageToPArticularUser(username, welcome2);
            try {
                sendPastNotifications(username);
            } catch (Exception e) {
                log.error("Error sending past notifications for {}: {}", username, e.getMessage(), e);
            }
        }
    }

    /**
     * This method is called when a user leaves the WebSocket connection.
     *
     * TAKEN FROM THE CHATSERVER TUTORIAL
     *
     * @param session
     * @throws IOException
     */
    @OnClose
    public void onClose(Session session) throws IOException {
        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        log.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    /**
     * This method is called when someone sends a notification.
     *
     * DEVELOPED FROM THE CHATSERVER TUTORIAL
     *
     * @param session
     * @param message
     * @throws IOException
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        log.info("[onMessage] " + username + ": " + message);

        try {
            ObjectMapper mapper = new ObjectMapper();
            Notifications notification = mapper.readValue(message, Notifications.class);

            // Only set timestamp if it's null (new message from client)
            if (notification.getTimestamp() == null) {
                notification.setTimestamp(new Date());
            }

            if (notification.getType() == NotificationType.ADMIN_BROADCAST) {
                // Broadcast message: do NOT mark as sent
                broadcast(mapper.writeValueAsString(notification));
                notificationsRepository.save(notification); // optional, just to store it
            } else {
                // Private notification
                Session recipientSession = usernameSessionMap.get(notification.getToUsername());
                if (recipientSession != null && recipientSession.isOpen()) {
                    // Recipient is online -> send immediately
                    sendMessageToPArticularUser(notification.getToUsername(), notification);
                    notification.setSent(true); // mark as sent only after delivery
                } else {
                    // Recipient offline -> keep sent = false
                    notification.setSent(false);
                }
                notificationsRepository.save(notification);
            }

            log.info("Notification saved to database");
        } catch (Exception e) {
            log.error("Failed to process message: {}", e.getMessage(), e);
        }
    }


    /**
     * This method is called upon an error with the websocket
     *
     * @param session
     * @param error
     * @throws IOException
     */
    @OnError
    public void onError(Session session, Throwable error) throws IOException {
        //find the username associated with the error and log the error
        String username = sessionUsernameMap.get(session);
        log.info("[onError] " + username + ": " + error.getMessage());
    }

    /**
     * Sends a notification to a specific user.
     *
     * MY THOUGHTS: this function would call a stringBuilder function that builds a generic message
     * for the types of notifications we offer.
     *
     * TAKEN FROM CHATSERVER TUTORIAL.
     *
     * @param username The username of the recipient.
     * @param notification  The notification to be sent.
     */
    private void sendMessageToPArticularUser(String username, Notifications notification) {
        Session session = usernameSessionMap.get(username);
        if (session == null || !session.isOpen()) {
            log.warn("[Notification Warning] No active session found or session closed for '{}'.", username);
            return;
        }

        String genericMessage;
        switch (notification.getType()) {
            case FRIEND_REQUEST:
                genericMessage = "[Friend Request] " + notification.getFromUsername() + " sent a friend request! Would you like to accept?";
                break;
            case FRIEND_ACCEPT:
                genericMessage = "[Friend Accept] " + notification.getFromUsername() + " accepted your friend request!";
                break;
            case FRIEND_REJECT:
                genericMessage = "[Friend Reject] " + notification.getFromUsername() + " rejected your friend request!";
                break;
            case ADMIN_BROADCAST:
                genericMessage = "[Broadcast] " + notification.getMessage(); // keep original message for broadcast
                break;
            case SERVER_MESSAGE:
                genericMessage = "[Server] " + notification.getMessage();
                break;
            default:
                genericMessage = "You have a new notification!";
        }

        try {
            session.getBasicRemote().sendText(genericMessage);
            log.info("[Notification Sent] To: {}, Message: {}", username, genericMessage);
        } catch (IOException e) {
            log.error("[Notification Exception] Failed to send to {}: {}", username, e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the server.
     *
     * TAKEN FROM CHATSERVER TUTORIAL
     *
     * @param message The message to be broadcasted to all users.
     */
    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

    /**
     * Implementation for storing and giving out past notifications for logged out Users
     *
     * The idea would be that any messages sent to the user when not in the session will be stored in a list
     * or an array which would be sent to them onOpen
     */
    private void sendPastNotifications(String username) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();

        // Private messages that haven't been sent
        List<Notifications> pastPrivate = notificationsRepository.findByToUsernameAndSentFalse(username);

        // Broadcasts: always send all broadcasts, no "sent" filter
        List<Notifications> broadcasts = notificationsRepository.findByType(NotificationType.ADMIN_BROADCAST);

        log.info("[Sending {} pending notifications] to {}", pastPrivate.size() + broadcasts.size(), username);
        Notifications unreadSize = new Notifications();
        unreadSize.setType(NotificationType.SERVER_MESSAGE);
        unreadSize.setTimestamp(new Date());
        unreadSize.setMessage(pastPrivate.size() + broadcasts.size() + " unread notification.");
        sendMessageToPArticularUser(username, unreadSize);

        // Send private messages
        for (Notifications n : pastPrivate) {
            try {
                sendMessageToPArticularUser(username, n);
                n.setSent(true); // mark private notifications as sent
                notificationsRepository.save(n);
            } catch (Exception e) {
                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
            }
        }

        /*
        For this, we would create a timestamp check to only give the user the notifications after their last login.
        This variable can be seen in the Profile which will become a check.
         */
        for (Notifications n : broadcasts) {
            try {
                sendMessageToPArticularUser(username, n);
            } catch (Exception e) {
                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
            }
        }
    }

}
