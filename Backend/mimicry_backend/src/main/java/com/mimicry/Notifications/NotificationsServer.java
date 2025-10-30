package com.mimicry.Notifications;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimicry.User.UserType;
import jakarta.annotation.PostConstruct;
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
 * Currently there is no security or authentification service since it was getting a tad complex. I think this is
 * something we will need to attempt to implement in the future.
 *
 * To run this application, please "mvn clean install"-ation in the terminal and then run the NotificationsApplication.java
 * file. You should see that the server is running in the logs. Then, the index.html file is STATIC, meaning you CAN
 * access it in the browser right now. Use http://localhost:8080/index.html to access!
 *
 * In index.html, you will enter a username and then if it connects properly, a dropdown will come with a recipient username
 * and a message box. You can also select the type of notification (we will implement types for the buttons a user presses) and
 * then it will send the message how you want it. Private notifications (friends) do not require a message since they are already
 * assigned a generic message based on type. Any admin broadcasts do require messages.
 *
 * We also have a past notification print system implemented and a clearing notification systems. All thoughts and ideas
 * for each aspect of the websocket are in the code's comments.
 */
@ServerEndpoint("/notifications/{username}")
@Component
public class NotificationsServer {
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

    @PostConstruct
    public void afterStartup() {
        log.info("WebSocket endpoint /notifications/{username} initialized successfully");
    }

    /**
     * The direct connect to a dummy database I made.
     */
    private static NotificationsRepository notificationsRepository;
    @Autowired
    public void setNotificationsRepository(NotificationsRepository repo) {
        NotificationsServer.notificationsRepository = repo;
    }

    private static UserNotificationRepository userNotificationRepository;
    @Autowired
    public void setUserNotificationRepository(UserNotificationRepository repo) {
        NotificationsServer.userNotificationRepository = repo;
    }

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
            Notifications welcome1 = new Notifications();
            welcome1.setType(NotificationsType.SERVER_MESSAGE);
            welcome1.setMessage("Welcome to the notification server, " + username);
            sendMessageToPArticularUser(username, welcome1);
            //send a message stating how many past notifications may have (the introduce)
            Notifications welcome2 = new Notifications();
            welcome2.setType(NotificationsType.SERVER_MESSAGE);
            welcome2.setMessage("Let's see if you have any messages from while you were gone!");
            sendMessageToPArticularUser(username, welcome2);

            //try to send the pastNotifications and if not, send an error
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
        //get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        //server side log
        log.info("[onClose] " + username);

        //remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    /**
     * This method is called when someone sends a notification.
     *
     * I also developed a CLEAR_NOTIFICATIONS enum that makes it so in the UI, the user
     * can decide to clear their notifications from the UI box as well as mark all the present
     * pastNotifications as read so they don't continue to populate in the person's inbox.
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
            //make a new ObjectMapper to derive the notifications from strings
            ObjectMapper mapper = new ObjectMapper();
            //derive the Notification object from the String inputted
            Notifications notification = mapper.readValue(message, Notifications.class);

            /**
             * Handling clear notifications.
             */
            if (notification.getType().equals(NotificationsType.CLEAR_NOTIFICATIONS)) {
                //fetch all unread notifications for this user
                UserNotifications recieve_notifications = userNotificationRepository.findByProfile_Player_Username(username);
                recieve_notifications.clearNotifications();
                userNotificationRepository.save(recieve_notifications);

                //send the user a message stating that their notifications have been cleared
                Notifications confirmation = new Notifications();
                confirmation.setType(NotificationsType.SERVER_MESSAGE);
                confirmation.setMessage("All notifications cleared.");
                confirmation.setTimestamp(new Date());
                sendMessageToPArticularUser(username, confirmation);

                //log that the notifications have been cleared for that specific user
                log.info("All notifications cleared for user {}", username);
                return;
            }

            //only set timestamp if it's null (new message from client)
            if (notification.getTimestamp() == null) {
                notification.setTimestamp(new Date());
            }

            // For broadcasts, check the SENDER's admin status
            if (notification.getType() == NotificationsType.ADMIN_BROADCAST) {
                UserNotifications senderNotifications = userNotificationRepository.findByProfile_Player_Username(username);

                if (senderNotifications == null) {
                    log.error("Sender notifications not found for user {}", username);
                    return;
                }

                boolean isAdmin = senderNotifications.getProfile().getPlayer().getType() == UserType.ADMIN;

                if (!isAdmin) {
                    Notifications adminError = new Notifications();
                    adminError.setType(NotificationsType.SERVER_MESSAGE);
                    adminError.setMessage("You are not allowed to perform this action. Must be an administrator.");
                    adminError.setTimestamp(new Date());
                    sendMessageToPArticularUser(username, adminError);
                    return;
                }

                // Broadcast to all currently connected users
                broadcast(mapper.writeValueAsString(notification));

                // Save a copy for EACH user so offline users get it when they log back in
                List<UserNotifications> allUserNotifications = userNotificationRepository.findAll();
                for (UserNotifications userNotif : allUserNotifications) {
                    String recipientUsername  = userNotif.getProfile().getPlayer().getUsername();
                    Session recipientSession = usernameSessionMap.get(recipientUsername);

                    if (recipientSession == null || !recipientSession.isOpen()) {
                        Notifications userCopy = new Notifications();
                        userCopy.setType(notification.getType());
                        userCopy.setMessage(notification.getMessage());
                        userCopy.setFromUsername(notification.getFromUsername());
                        userCopy.setToUsername(recipientUsername);
                        userCopy.setTimestamp(notification.getTimestamp());
                        userCopy.setUserNotifications(userNotif);
                        userCopy.setRead(false);

                        notificationsRepository.save(userCopy);
                    }
                }

                log.info("Broadcast notification saved for all users");
                return;
            }

// For regular messages, get recipient notifications
            UserNotifications recipientNotifications = userNotificationRepository.findByProfile_Player_Username(notification.getToUsername());
            if (recipientNotifications == null) {
                log.error("Recipient notifications not found for user {}", notification.getToUsername());
                return;
            }

            notification.setUserNotifications(recipientNotifications);

// Send to the RECIPIENT (toUsername), not the sender (fromUsername)
            Session recipientSession = usernameSessionMap.get(notification.getToUsername());
            log.info("Attempting to send to: {}, Session exists: {}, Session open: {}",
                    notification.getToUsername(),
                    recipientSession != null,
                    recipientSession != null ? recipientSession.isOpen() : "N/A");

            if (recipientSession != null && recipientSession.isOpen()) {
                // Recipient is online - send immediately
                sendMessageToPArticularUser(notification.getToUsername(), notification);
                notification.setRead(true);
                log.info("Message sent to online user: {}", notification.getToUsername());
            } else {
                // Recipient is offline - save as unread
                notification.setRead(false);
                log.info("Recipient offline, saving as unread for: {}", notification.getToUsername());
            }

            notificationsRepository.save(notification);
            log.info("Notification saved to database for user: {}", notification.getToUsername());
        } catch (Exception e) {
            log.error("Failed to process message: {}", e.getMessage(), e);
        }
    }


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
        //create a new mapper object to read strings
        ObjectMapper mapper = new ObjectMapper();

        UserNotifications recieverNotifications = userNotificationRepository.findByProfile_Player_Username(username);
        //fetch private messages that haven't been sent via repository methods
        List<Notifications> pastPrivate = notificationsRepository.findUnreadByUsername(username);
        //fetch all admin broadcasts that have not been seen via repository methods
        List<Notifications> broadcasts = notificationsRepository.findByToUsernameAndTypeAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);

        //find the session associated with this user and check if it exists
        Session session = usernameSessionMap.get(username);
        if (session == null || !session.isOpen()) return;

        // ✅ ADDED: Remove duplicates based on message content and timestamp
        Set<String> seenBroadcasts = new HashSet<>();
        List<Notifications> uniqueBroadcasts = new ArrayList<>();
        for (Notifications n : broadcasts) {
            String key = n.getMessage() + "|" + n.getTimestamp();
            if (!seenBroadcasts.contains(key)) {
                seenBroadcasts.add(key);
                uniqueBroadcasts.add(n);
            }
        }

        //this section will notify the user how many pastNotifications are present to be viewed
        //this comes through as a SERVER_MESSAGE type
        Notifications unreadCount = new Notifications();
        unreadCount.setType(NotificationsType.SERVER_MESSAGE);
        unreadCount.setMessage(pastPrivate.size() + broadcasts.size() + " unread notification(s).");
        if (unreadCount.getTimestamp() == null) unreadCount.setTimestamp(new Date());
        unreadCount.setUserNotifications(recieverNotifications);
        sendMessageToPArticularUser(username, unreadCount);

        //send the private unread messages first
        for (Notifications n : pastPrivate) {
            try {
                //do not overwrite the original timestamp
                sendMessageToPArticularUser(username, n);
                //mark as sent in database
                n.setRead(true);
                //save in the database
                notificationsRepository.save(n);
            } catch (Exception e) {
                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
            }
        }

        /**
         * FUTURE IMPLEMENTATION: with the clear notifications system, we may not want to do this but
         * the thought I had was we would compare the Profile's last login attempt timestamp or logout with
         * the most recent broadcasts that aren't cleared and only send the one's that the user wasn't logged in for.
         */
        //send the admin broadcasts second
        for (Notifications n : broadcasts) {
            try {
                sendMessageToPArticularUser(username, n);
                n.setRead(true);
                notificationsRepository.save(n);
            } catch (Exception e) {
                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
            }
        }
    }

}

