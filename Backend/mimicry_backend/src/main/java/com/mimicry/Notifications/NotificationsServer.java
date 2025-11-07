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
            welcomeMessage(username);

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

        ObjectMapper mapper = new ObjectMapper();
        /*
        Try to send a Notifications object as it is needed. If it fails, catch the exception.
         */
        try {
            /*
            The mapper derives the Notifications object via inputting the current structure of a Notifications
            class object via the mapper to match and format the string message.
             */
            NotificationDTO notificationDTO = mapper.readValue(message, NotificationDTO.class);

            // ----------------------
            // Clearing Notifications
            // -----------------------
            if (notificationDTO.getType().equals(NotificationsType.CLEAR_NOTIFICATIONS)) {
                clearAllNotifications(username);
                return;
            }

            // -------------------------------
            // Clearing a SINGLE Notification
            // -------------------------------
            if (notificationDTO.getType().equals(NotificationsType.CLEAR_SINGLE_NOTIFICATION)) {
                clearSingleNotification(notificationDTO.getId(), username);
            }


            // -------------------------
            // Sending admin broadcasts
            // -------------------------
            if (notificationDTO.getType().equals(NotificationsType.ADMIN_BROADCAST)) {
                //check if the sender is a admin user and send error notification if not an admin
                Profile senderProfile = profileRepository.findByPlayer_Username(notificationDTO.getFromUsername());
                if (!checkSenderAdmin(senderProfile)){
                    return;
                }
                broadcast(notificationDTO.getMessage());

                return;
            }

            // --------------------------------------
            // Find the recievers UserNotifications
            // --------------------------------------
            UserNotifications recipientContainer = userNotificationRepository.findByProfile_Player_Username(notificationDTO.getToUsername());
            if (recipientContainer == null) {
                log.warn("No UserNotifications found for username '{}'",  notificationDTO.getToUsername());
                return;
            }
            //map DTO back to entity
            Notifications notification = new Notifications();
            notification.setToUsername(notificationDTO.getToUsername());
            notification.setFromUsername(notificationDTO.getFromUsername());
            notification.setMessage(notificationDTO.getMessage());
            notification.setType(notificationDTO.getType());
            notification.setTimestamp(notificationDTO.getTimestamp() != null ? notificationDTO.getTimestamp() : new Date());
            notification.setRead(false);
            notification.setUserNotifications(recipientContainer);

            // ------------------------------
            // Sending private notifications
            // ------------------------------
            Session recipientSession = usernameSessionMap.get(notification.getToUsername());
            if (recipientSession != null && recipientSession.isOpen()) {
                sendMessageToPArticularUser(notification.getToUsername(), notification);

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
            //convert the entitiy to DTO to prevent lazy-loading issues
            NotificationDTO notificationDTO = NotificationDTO.fromEntity(notification);
            //write the notification message as a string
            String jsonMessage  = mapper.writeValueAsString(notificationDTO);
            //send the notification to the user's session
            session.getBasicRemote().sendText(jsonMessage);
            //log the notification being sent
            log.info("[Notification Sent] To: {}, Message: {}", username, notificationDTO.getMessage());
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
    private void broadcast(String message) throws IOException {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                UserNotifications userNotifications = userNotificationRepository.findByProfile_Player_Username(username);
                if (userNotifications == null){
                    return;
                }
                Notifications broadcastCopy = new Notifications();
                broadcastCopy.setUserNotifications(userNotifications);
                broadcastCopy.setType(NotificationsType.ADMIN_BROADCAST);
                broadcastCopy.setMessage(message);
                broadcastCopy.setTimestamp(new Date());
                broadcastCopy.setFromUsername("ADMIN");
                broadcastCopy.setToUsername(username);
                broadcastCopy.setRead(false);

                notificationsRepository.save(broadcastCopy);
                sendMessageToPArticularUser(username, broadcastCopy);
            } catch (Exception e) {
                log.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

    // ------------------------------------
    // Sending Past Notifications to Users
    // ------------------------------------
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
        if (container == null) {
            log.warn("No UserNotifications found for '{}'.", username);
            return;
        }
        // Get unread private notifications (excluding broadcasts)
        List<Notifications> pastPrivate = notificationsRepository
                .findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);

        // Get unread broadcast notifications for this user
        List<Notifications> unreadBroadcasts = notificationsRepository
                .findByUserNotificationsAndTypeAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);

        Session session = usernameSessionMap.get(username);
        if (session == null || !session.isOpen()) return;

        // Send total unread count
        Notifications unreadCount = sendUnreadCount(username);
        unreadCount.setMessage(pastPrivate.size() + unreadBroadcasts.size() + " unread notification(s).");
        sendMessageToPArticularUser(username, unreadCount);

        // Send unread private notifications
        for (Notifications n : pastPrivate) {
            try {
                sendMessageToPArticularUser(username, n);
                // Optionally mark as read only when user clears manually
            } catch (Exception e) {
                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
            }
        }

        // Send unread broadcasts
        for (Notifications n : unreadBroadcasts) {
            try {
                sendMessageToPArticularUser(username, n);
            } catch (Exception e) {
                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
            }
        }
    }

    /**
     * Helper method for greeting Notification seen in OnOpen
     */
    private void welcomeMessage(String username){
        Notifications n = new Notifications();
        n.setType(NotificationsType.SERVER_MESSAGE);
        n.setToUsername(username);
        n.setMessage("Let's see if you have any messages from while you were gone!");
        sendMessageToPArticularUser(username, n);
    }

    /**
     * Helper method for clearing all notifications
     */
    private void clearAllNotifications(String username){
        UserNotifications container = userNotificationRepository.findByProfile_Player_Username(username);
        if (container == null){
            return;
        }

        // Clear unread private notifications
        List<Notifications> unreadPrivate = notificationsRepository
                .findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
        for (Notifications n : unreadPrivate) {
            n.setRead(true);
            notificationsRepository.save(n);
        }

        // Clear unread broadcast notifications for this user only
        List<Notifications> unreadBroadcasts = notificationsRepository
                .findByUserNotificationsAndTypeAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
        for (Notifications n : unreadBroadcasts) {
            n.setRead(true);
            notificationsRepository.save(n);
        }

        Notifications confirmation = sendConfirmationNotification(username);
        confirmation.setMessage("All notifications cleared");
        sendMessageToPArticularUser(username, confirmation);

        log.info("All notifications cleared for user {}",username);
    }

    private void clearSingleNotification(Long notificationId, String username){
        Optional<Notifications> optNotification = notificationsRepository.findById(notificationId);
        if (optNotification.isEmpty()){
            Notifications n = sendErrorNotification(username);
            n.setMessage("Notification not found");
            sendMessageToPArticularUser(username, n);
            return;
        }

        Notifications target = optNotification.get();
        // Ensure the notification belongs to the user
        if (!username.equals(target.getToUsername())){
            Notifications n = sendErrorNotification(username);
            n.setMessage("You do not have permission to clear this notification");
            sendMessageToPArticularUser(username, n);
            return;
        }

        target.setRead(true);
        Notifications confirmation = sendConfirmationNotification(username);
        confirmation.setMessage("Notification cleared");
        sendMessageToPArticularUser(username, confirmation);
        log.info("Notification {} cleared for user {}", notificationId, username);
    }

    private Notifications sendErrorNotification(String username){
        Notifications error = new Notifications();
        error.setType(NotificationsType.SERVER_MESSAGE);
        error.setToUsername(username);
        error.setTimestamp(new Date());
        return error;
    }

    private Notifications sendConfirmationNotification(String username){
        Notifications confirmation = new Notifications();
        confirmation.setType(NotificationsType.SERVER_MESSAGE);
        confirmation.setToUsername(username);
        confirmation.setTimestamp(new Date());
        return confirmation;
    }

    private boolean checkSenderAdmin(Profile profile){
        if (profile == null || !profile.isAdmin()){
            Notifications error = sendErrorNotification(profile.getPlayer().getUsername());
            error.setMessage("Sorry, you are not allowed to perform this action. Must be an Admin");
            sendMessageToPArticularUser(profile.getPlayer().getUsername(), error);
            log.warn("User {} attempted admin broadcast without permission", profile.getPlayer().getUsername());
            return false;
        }
        return true;
    }

    private Notifications sendUnreadCount(String username){
        Notifications unread = new Notifications();
        unread.setType(NotificationsType.SERVER_MESSAGE);
        unread.setToUsername(username);
        unread.setTimestamp(new Date());
        return unread;
    }
}

