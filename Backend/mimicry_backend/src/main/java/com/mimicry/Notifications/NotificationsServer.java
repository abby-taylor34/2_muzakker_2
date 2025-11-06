package com.mimicry.Notifications;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

/**
 * @Author: Abby Taylor
 * @Date: 10/29/2025 (when I imported the files from the experiment)
 *
 * In NotificationServer you will find the general groundwork for a simple version of Notifications implement.
 *
 * The various methods are defined: OnOpen, OnMessage, OnError, OnClose. These each contain a general ground work with
 * OnMessage being the most complex since it takes care of sending all types and handling Notifications.
 *
 * We also have a past notification print system implemented and a clearing notification systems. All thoughts and ideas
 * for each aspect of the websocket are in the code's comments.
 */
@ServerEndpoint("/notifications/{username}")
@Component
public class NotificationsServer {
    /**
     * These Hashtable's map the username to a session and vice versa. This is so we know they exist
     * in the server and are active.
     */
    private static Map<String, Session> usernameSessionMap= new Hashtable<>();
    private static Map<Session, String> sessionUsernameMap= new Hashtable<>();
    /**
     * Logger is the way our console continues to output certain logs such as if a user connected,
     * notifications being sent, messages, etc.
     */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    // --------------------
    // Repositories needed
    // --------------------
    /**
     * The direct connect to the Notifications DB.
     */
    private static NotificationsRepository notificationsRepository;
    @Autowired
    public void setNotificationsRepository(NotificationsRepository repo) {
        NotificationsServer.notificationsRepository = repo;
    }
    /**
     * Direct connection to the UserNotifications DB.
     */
    private static UserNotificationRepository userNotificationRepository;
    @Autowired
    public void setUserNotificationRepository(UserNotificationRepository repo) {
        NotificationsServer.userNotificationRepository = repo;
    }
    /**
     * Direct connection to the Profile DB.
     */
    private static ProfileRepository profileRepository;
    @Autowired
    public void setProfileRepository(ProfileRepository repo) {
        NotificationsServer.profileRepository = repo;
    }

    // ------------
    // OnOpen
    // ------------
    /**
     * This method is called when a new WebSocket connection is established.
     *
     * DEVELOPED FROM THE CHAT SERVER TUTORIAL
     *
     * @param session represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        // server side log
        log.info("[onOpen] " + username);

        //handles the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }
        else {
            //map current session with username
            sessionUsernameMap.put(session, username);
            //map current username with session
            usernameSessionMap.put(username, session);

            //send a generic welcome message as an notification
            /**
             * Helper method soon!
             */
            Notifications welcome1 = new Notifications();
            welcome1.setType(NotificationsType.SERVER_MESSAGE);
            welcome1.setToUsername(username);
            welcome1.setMessage("Welcome to the notification server, " + username);
            sendMessageToPArticularUser(username, welcome1);
            //send a message stating how many past notifications may have (the introduce)
            Notifications welcome2 = new Notifications();
            welcome2.setType(NotificationsType.SERVER_MESSAGE);
            welcome2.setToUsername(username);
            welcome2.setMessage("Let's see if you have any messages from while you were gone!");
            sendMessageToPArticularUser(username, welcome2);

            //try to send the pastNotifications and if it fails, send an error
            try {
                sendPastNotifications(username);
            } catch (Exception e) {
                log.error("Error sending past notifications for {}: {}", username, e.getMessage(), e);
            }
        }
    }

    // -------------
    // OnClose
    // -------------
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
        //get the username from session-username mapping
        String username = sessionUsernameMap.get(session);
        //server side log
        log.info("[onClose] " + username);

        //remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    // ------------
    // OnMessage
    // ------------
    /**
     * This method is called when someone sends a notification. We check each type of the "message" being sent which
     * is a String JSON object of the Notifications object. Each type is handled differently with different checks and
     * specific messages.
     *
     * For clearing our notifications, when someone presses the "Clear Notifications" button via the frontend,
     * it sends the Notification type as CLEAR_NOTIFICATIONS and this clears all unread Notifications objects
     * in the UserNotifications specific to the Profile.
     *
     * For clearing singular notifications, when someone long-clicks on a Notifications object via the frontend,
     * it sends the Notification type CLEAR_SINGLE_NOTIFICATION and this clears that specific Notifications object
     * via their unique id (marks as read)
     *
     * DEVELOPED FROM THE CHATSERVER TUTORIAL
     *
     * @param session
     * @param message
     * @throws IOException
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        //find the username from the session and log the connection via log
        String username = sessionUsernameMap.get(session);
        log.info("[onMessage] " + username + ": " + message);

        /*
        Try to send a Notifications object as it is needed. If it fails, catch the exception.
         */
        try {
            /*
            The mapper derives the Notifications object via inputting the current structure of a Notifications
            class object via the mapper to match and format the string message.
             */
            ObjectMapper mapper = new ObjectMapper();
            Notifications notification = mapper.readValue(message, Notifications.class);

            // ----------------------
            // Clearing Notifications
            // -----------------------
            if (notification.getType().equals(NotificationsType.CLEAR_NOTIFICATIONS)) {
                UserNotifications container = userNotificationRepository.findByProfile_Player_Username(username);
                if (container != null){
                    List<Notifications> unreadPrivate = notificationsRepository.findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
                    for (Notifications n : unreadPrivate){
                        n.setRead(false);
                        notificationsRepository.save(n);
                    }
                }

                List<Notifications> unreadBroadcasts = notificationsRepository.findByTypeAndReadFalse(NotificationsType.ADMIN_BROADCAST);
                for (Notifications broadcast : unreadBroadcasts) {
                    // Instead of changing the broadcast itself, create a user-specific tracking object
                    // e.g., clone or link via UserNotifications if you track individual "read" flags
                    // Here we mark a copy as read for the user
                    Notifications userCopy = new Notifications();
                    userCopy.setUserNotifications(container);
                    userCopy.setType(broadcast.getType());
                    userCopy.setMessage(broadcast.getMessage());
                    userCopy.setFromUsername(broadcast.getFromUsername());
                    userCopy.setToUsername(username);
                    userCopy.setTimestamp(new Date());
                    userCopy.setRead(true);
                    notificationsRepository.save(userCopy);
                }
                //send the user a message stating that their notifications have been cleared
                Notifications confirmation = new Notifications();
                confirmation.setType(NotificationsType.SERVER_MESSAGE);
                confirmation.setToUsername(username);
                confirmation.setMessage("All notifications cleared.");
                confirmation.setTimestamp(new Date());
                sendMessageToPArticularUser(username, confirmation);

                //log that the notifications have been cleared for that specific user
                log.info("All notifications cleared for user {}", username);
                return;
            }

            // -------------------------------
            // Clearing a SINGLE Notification
            // -------------------------------
            if (notification.getType().equals(NotificationsType.CLEAR_SINGLE_NOTIFICATION)) {
                /*
                This is the notification id from the cleared notification. When the user long clicks or whatever,
                it should be sending the id of the notification clicked. Then, the frontend should change the type
                of the notifications object to be CLEAR_SINGLE_NOTIFICATIONS or however you want to do it.
                 */
                Long notificationId = notification.getId();
                String single_username = sessionUsernameMap.get(session);

                Optional<Notifications> optNotification = notificationsRepository.findById(notificationId);
                if (optNotification.isEmpty()){
                    Notifications error = new Notifications();
                    error.setType(NotificationsType.SERVER_MESSAGE);
                    error.setToUsername(username);
                    error.setMessage("Notification not found");
                    sendMessageToPArticularUser(username, error);
                    return;
                }

                Notifications target = optNotification.get();
                if (!username.equals(target.getToUsername())) {
                    Notifications error = new Notifications();
                    error.setType(NotificationsType.SERVER_MESSAGE);
                    error.setToUsername(username);
                    error.setMessage("You do not have permission to clear this notification");
                    sendMessageToPArticularUser(username, error);
                    return;
                }

                target.setRead(true);
                notificationsRepository.save(target);

                Notifications confirmation = new Notifications();
                confirmation.setType(NotificationsType.SERVER_MESSAGE);
                confirmation.setToUsername(username);
                confirmation.setMessage("Notification cleared.");
                sendMessageToPArticularUser(username, confirmation);
                log.info("Notification {} cleared for user {}", notificationId, username);
                return;
            }

            //only set timestamp if it's null (new message from client)
            if (notification.getTimestamp() == null) {
                notification.setTimestamp(new Date());
            }

            // --------------------------------------
            // Find the recievers UserNotifications
            // --------------------------------------
            UserNotifications recipientContainer = userNotificationRepository.findByProfile_Player_Username(notification.getToUsername());
            if (recipientContainer == null) {
                log.warn("No UserNotifications found for username '{}'",  notification.getToUsername());
                return;
            }
            //attach to the existing container
            notification.setUserNotifications(recipientContainer);

            // -------------------------
            // Sending admin broadcasts
            // -------------------------
            if (notification.getType().equals(NotificationsType.ADMIN_BROADCAST)) {
                //check if the sender is a admin user and send error notification if not an admin
                /**
                 * Can be a helper function!
                 */
                Profile senderProfile = profileRepository.findByPlayer_Username(notification.getFromUsername());
                if (senderProfile == null || !senderProfile.isAdmin()){
                    Notifications error = new  Notifications();
                    error.setType(NotificationsType.SERVER_MESSAGE);
                    error.setToUsername(notification.getFromUsername());
                    error.setMessage("Sorry, you are not allowed to perform this action.");
                    error.setTimestamp(new Date());
                    sendMessageToPArticularUser(notification.getFromUsername(), error);
                    log.warn("User {} attempted admin broadcast without permission",  notification.getFromUsername());
                    return;
                }
                //set the broadcast as false and send it via the broadcast method
                notification.setRead(false);
                broadcast(mapper.writeValueAsString(notification));
            }
            // ------------------------------
            // Sending private notifications
            // ------------------------------
            else {
                Session recipientSession = usernameSessionMap.get(notification.getToUsername());
                if (recipientSession != null && recipientSession.isOpen()) {
                    sendMessageToPArticularUser(notification.getToUsername(), notification);
                    notification.setRead(true);
                } else {
                    notification.setRead(false);
                }
            }
            //save the notification sent to the DB and log the save
            notificationsRepository.save(notification);
            log.info("Notification saved to database");
        } catch (Exception e) {
            //log the error for failure to process the notification
            log.error("Failed to process message: {}", e.getMessage(), e);
        }
    }

    // ----------
    // OnError
    // ----------
    /**
     * This method is called upon an error with the websocket
     *
     * TAKEN FROM THE CHAT SERVER TUTORIAL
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
     * Various helper methods for Notifications
     */

    // ----------------------------------------------------------
    // Send a message to a specific user (private notifications)
    // ----------------------------------------------------------
    /**
     * Sends a notification to a specific user. This function takes in the case, or type, or
     * a Notification and creates a generic string for it unless if it isn't a private
     * type Notification. If it is not a friend related message, it keeps the space to let the user
     * make their own message.
     *
     * DEVELOPED FROM THE CHAT SERVER TUTORIAL
     *
     * @param username The username of the recipient.
     * @param notification  The notification to be sent.
     */
    private void sendMessageToPArticularUser(String username, Notifications notification) {
        //get the session for the user
        Session session = usernameSessionMap.get(username);
        //if the session doesn't exist
        if (session == null || !session.isOpen()) {
            log.warn("[Notification Warning] No active session found or session closed for '{}'.", username);
            return;
        }
        //try to send a generic message for the notification type
        try {
            ObjectMapper mapper = new ObjectMapper();
            //ensure timestamp is never null
            if (notification.getTimestamp() == null) {
                notification.setTimestamp(new Date());
            }

            //build the generic messages
            switch (notification.getType()) {
                case FRIEND_REQUEST:
                    notification.setMessage(notification.getFromUsername() + " sent a friend request! Would you like to accept?");
                    break;
                case FRIEND_ACCEPT:
                    notification.setMessage(notification.getFromUsername() + " accepted your friend request!");
                    break;
                case FRIEND_REJECT:
                    notification.setMessage(notification.getFromUsername() + " rejected your friend request!");
                    break;
                case SERVER_MESSAGE:
                    //the system continues after a server message unless if the server is force quit
                case ADMIN_BROADCAST:
                    //message is kept as it
                    break;
                default:
                    notification.setMessage("You have a new notification!");
            }
            //write the notification message as a string
            String jsonMessage  = mapper.writeValueAsString(notification);
            //send the notification to the user's session
            session.getBasicRemote().sendText(jsonMessage);
            //log the notification being sent
            log.info("[Notification Sent] To: {}, Message: {}", username, notification.getMessage());
        } catch (IOException e) {
            log.error("[Notification Exception] Failed to send to {}: {}", username, e.getMessage());
        }
    }

    // ---------------------------
    // Broadcasting the messages
    // ---------------------------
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

    // ------------------------
    /**
     * Implementation for storing and giving out past notifications for logged out Users
     *
     * The idea would be that any messages sent to the user when not in the session will be stored in a list
     * or an array which would be sent to them onOpen
     */
    private void sendPastNotifications(String username) throws JsonProcessingException {
        //create a new mapper object to read strings
        ObjectMapper mapper = new ObjectMapper();

        UserNotifications container = userNotificationRepository.findByProfile_Player_Username(username);
        List<Notifications> pastPrivate = (container != null)
                ? notificationsRepository.findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST)
                : new ArrayList<>();

        List<Notifications> broadcasts = notificationsRepository.findByTypeAndReadFalse(NotificationsType.ADMIN_BROADCAST);

        Session session = usernameSessionMap.get(username);
        if (session == null || !session.isOpen()) {
            return;
        }

        Notifications unreadCount = new Notifications();
        unreadCount.setType(NotificationsType.SERVER_MESSAGE);
        unreadCount.setToUsername(username);
        unreadCount.setTimestamp(new Date());
        unreadCount.setMessage(pastPrivate.size() + broadcasts.size() + " unread notification(s).");
        sendMessageToPArticularUser(username, unreadCount);

        for (Notifications n : pastPrivate){
            try {
                sendMessageToPArticularUser(username, n);
                n.setRead(true);
                notificationsRepository.save(n);
            }catch (Exception e){
                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
            }
        }

        for (Notifications n : broadcasts){
            try {
                sendMessageToPArticularUser(username, n);
            } catch (Exception e){
                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
            }
        }
    }

    /**
     * Helper method for greeting Notification seen in OnOpen
     */

    /**
     *
     */
}

