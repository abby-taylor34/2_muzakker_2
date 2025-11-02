package com.mimicry.Notifications;

import com.mimicry.User.UserType;
import jakarta.websocket.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.util.*;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025 (version 1 done)
 *
 * In NotificationServer you will find the general groundwork for the NotificationWebsocket implementation.
 *
 * Currently there is no security or authentification service since it was getting a tad complex. I think this is
 * something we will need to attempt to implement in the future.
 *
 * To run this application, please "mvn clean install"-ation in the terminal and then run the MimicryMain application.
 * From there, the test HTML is static which means you can search it up using http://localhost:8080/index.html in your
 * browser of choice after you get the WebSocket running.
 *
 * In index.html, you will enter a username and then if it connects properly, a dropdown will come with a recipient username
 * and a message box. You can also select the type of notification (we will implement types for the buttons a user presses) and
 * then it will send the message how you want it. Private notifications (friends) do not require a message since they are already
 * assigned a generic message based on type. Any admin broadcasts do require messages.
 *
 * We also have a past notification print system implemented and a clearing notification systems. All thoughts and ideas
 * for each aspect of the websocket are in the code's comments.
 */
@Controller
@Slf4j
@RequiredArgsConstructor
public class NotificationsServer {

    private final NotificationsService notificationsService;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    @MessageMapping("/sendFriendRequest")
    public void sendFriendRequest(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend request from {} to {}", sessionUsername, notifications.getToUsername());

        //verify the sender matches the session user (for security reasons)
        if (!sessionUsername.equals(notifications.getFromUsername())) {
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }

        //process asynchronously
        notificationsService.processFriendRequest(notifications);
    }

    @MessageMapping("/sendFriendAccept")
    public void sendFriendAccept(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend accept from {} to {}", sessionUsername, notifications.getToUsername());
        if (!sessionUsername.equals(notifications.getFromUsername())) {
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }
        notificationsService.processFriendAccept(notifications);
    }

    @MessageMapping("/sendFriendReject")
    public void sendFriendReject(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend reject from {} to {}", sessionUsername, notifications.getToUsername());

        if (!sessionUsername.equals(notifications.getToUsername())) {
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }
        notificationsService.processFriendReject(notifications);
    }

    @MessageMapping("/sendBroadcast")
    public void sendBroadcast(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received broadcast from {}", sessionUsername);

        //inherently verifys the sender
        UserNotifications senderNotifications = userNotificationRepository.findByProfile_Player_Username(sessionUsername);
        if (senderNotifications == null) {
            log.error("Sender not found {}", sessionUsername);
            sendErrorToUser(sessionUsername, "User not found");
            return;
        }

        boolean isAdmin = senderNotifications.getProfile().getPlayer().getType() == UserType.ADMIN;

        if (!isAdmin){
            log.warn("Non-admin user {} attempted to send a broadcast", sessionUsername);
            sendErrorToUser(sessionUsername, "Permission denied: admin use only");
            return;
        }

        //use the session username
        notifications.setFromUsername(sessionUsername);
        notificationsService.processBroadcast(notifications);
    }

    @MessageMapping("/clearNotifications")
    public void clearNotifications(SimpMessageHeaderAccessor headerAccessor) {
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Clearing notifications for {}", sessionUsername);
        notificationsService.processClearNotifications(sessionUsername);
    }

    private String getSessionUsername(SimpMessageHeaderAccessor headerAccessor) {
        Map<String, Object> attrs = headerAccessor.getSessionAttributes();
        if (attrs == null || !attrs.containsKey("username")){
            log.warn("Session has no username attribute!");
            return null;
        }
        return (String) attrs.get("username");
    }

    private void sendErrorToUser(String username, String errorMessage){
        Notifications errorNotif = new Notifications();
        errorNotif.setType(NotificationsType.ERROR);
        errorNotif.setMessage(errorMessage);
        simpMessagingTemplate.convertAndSendToUser(username, "/queue/errors", errorNotif);
    }
//    /**
//     * These Hashtable's map the username to a session and vice versa. This is so we know they exist
//     * in the server. I think this can become a authentification service eventually(?)
//     */
//    private static Map<String, Session> usernameSessionMap= new Hashtable<>();
//    private static Map<Session, String> sessionUsernameMap= new Hashtable<>();
//
//    /**
//     * Logger is the way our console continues to output certain logs such as if a user connected,
//     * notifications being sent, messages, etc.
//     */
//    private final Logger log = LoggerFactory.getLogger(this.getClass());
//
//    /**
//     * After a confirmed startup, the log gets a successful notification that the WebSocket was
//     * started correctly and is running.
//     */
//    @PostConstruct
//    public void afterStartup() {
//        log.info("WebSocket endpoint /notifications/{username} initialized successfully");
//    }
//
//    /**
//     * The direct connect to the Notifications DB.
//     */
//    private static NotificationsRepository notificationsRepository;
//    @Autowired
//    public void setNotificationsRepository(NotificationsRepository repo) {
//        NotificationsServer.notificationsRepository = repo;
//    }
//
//    /**
//     * The direct connect to the UserNotifications DB
//     */
//    private static UserNotificationRepository userNotificationRepository;
//    @Autowired
//    public void setUserNotificationRepository(UserNotificationRepository repo) {
//        NotificationsServer.userNotificationRepository = repo;
//    }
//
//    /**
//     * This method is called when a new WebSocket connection is established.
//     *
//     * DEVELOPED FROM THE CHAT SERVER TUTORIAL
//     *
//     * @param session represents the WebSocket session for the connected user.
//     * @param username username specified in path parameter.
//     */
//    @OnOpen
//    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
//
//        // server side log
//        log.info("[onOpen] " + username);
//
//        //handles the case of a duplicate username
//        if (usernameSessionMap.containsKey(username)) {
//            session.getBasicRemote().sendText("Username already exists");
//            session.close();
//        }
//        else {
//            //map current session with username
//            sessionUsernameMap.put(session, username);
//            //map current username with session
//            usernameSessionMap.put(username, session);
//
//            //send a generic welcome message as an notification
//            Notifications welcome1 = new Notifications();
//            welcome1.setType(NotificationsType.SERVER_MESSAGE);
//            welcome1.setMessage("Welcome to the notification server, " + username);
//            sendMessageToPArticularUser(username, welcome1);
//            //send a message stating how many past notifications may have (the introduce)
//            Notifications welcome2 = new Notifications();
//            welcome2.setType(NotificationsType.SERVER_MESSAGE);
//            welcome2.setMessage("Let's see if you have any messages from while you were gone!");
//            sendMessageToPArticularUser(username, welcome2);
//
//            //try to send the pastNotifications and if not, send an error
//            try {
//                sendPastNotifications(username);
//            } catch (Exception e) {
//                log.error("Error sending past notifications for {}: {}", username, e.getMessage(), e);
//            }
//        }
//    }
//
//    /**
//     * This method is called when a user leaves the WebSocket connection.
//     *
//     * TAKEN FROM THE CHATSERVER TUTORIAL
//     *
//     * @param session
//     * @throws IOException
//     */
//    @OnClose
//    public void onClose(Session session) throws IOException {
//        //get the username from session-username mapping
//        String username = sessionUsernameMap.get(session);
//
//        //server side log
//        log.info("[onClose] " + username);
//
//        //remove user from memory mappings
//        sessionUsernameMap.remove(session);
//        usernameSessionMap.remove(username);
//    }
//
//    /**
//     * This method is called when someone sends a notification.
//     *
//     * I also developed a CLEAR_NOTIFICATIONS enum that makes it so in the UI, the user
//     * can decide to clear their notifications from the UI box as well as mark all the present
//     * pastNotifications as read so they don't continue to populate in the person's inbox.
//     *
//     * DEVELOPED FROM THE CHATSERVER TUTORIAL
//     *
//     * @param session
//     * @param message
//     * @throws IOException
//     */
//    @OnMessage
//    public void onMessage(Session session, String message) throws IOException {
//        //get the specific session the user is involved in and log the connection
//        String username = sessionUsernameMap.get(session);
//        log.info("[onMessage] " + username + ": " + message);
//
//        //try to handle the message
//        try {
//            //make a new ObjectMapper to derive the notifications from strings
//            ObjectMapper mapper = new ObjectMapper();
//            //derive the Notification object from the String inputted
//            Notifications notification = mapper.readValue(message, Notifications.class);
//
//            /**
//             * Handling the clear notifications function and type.
//             */
//            if (notification.getType().equals(NotificationsType.CLEAR_NOTIFICATIONS)) {
//                //fetch all unread notifications for this user specifically
//                UserNotifications recieve_notifications = userNotificationRepository.findByProfile_Player_Username(username);
//                //clear the notifications using a helper method contained in UserNotifications
//                recieve_notifications.clearNotifications();
//                //save the notification to the userNotificationRepository
//                userNotificationRepository.save(recieve_notifications);
//
//                //send the user a message stating that their notifications have been cleared
//                Notifications confirmation = new Notifications();
//                //make the notification a SERVER_MESSAGE for handling purposes
//                confirmation.setType(NotificationsType.SERVER_MESSAGE);
//                confirmation.setMessage("All notifications cleared.");
//                confirmation.setTimestamp(new Date());
//                sendMessageToPArticularUser(username, confirmation);
//
//                //log that the notifications have been cleared for that specific user
//                log.info("All notifications cleared for user {}", username);
//                return;
//            }
//
//            //only set timestamp if it's null (new message from client)
//            if (notification.getTimestamp() == null) {
//                notification.setTimestamp(new Date());
//            }
//
//            /**
//             * For broadcasts specifically, check if the user sending it is a ADMIN user since
//             * that is a condition to sending broadcast types.
//             *
//             * Start with a general check to see if the NotificationsType is an ADMIN_BROADCAST
//             */
//            if (notification.getType() == NotificationsType.ADMIN_BROADCAST) {
//                //find the UserNotifications for the Profile player associated with the username
//                UserNotifications senderNotifications = userNotificationRepository.findByProfile_Player_Username(username);
//
//                //if the UserNotifications is null, log that there was no Notifications found
//                if (senderNotifications == null) {
//                    log.error("Sender notifications not found for user {}", username);
//                    return;
//                }
//
//                //check to see if the user is an Admin
//                boolean isAdmin = senderNotifications.getProfile().getPlayer().getType() == UserType.ADMIN;
//                //if the person is not an admin
//                if (!isAdmin) {
//                    //create a SERVER_MESSAGE stating that the person is not an admin and send it
//                    Notifications adminError = new Notifications();
//                    adminError.setType(NotificationsType.SERVER_MESSAGE);
//                    adminError.setMessage("You are not allowed to perform this action. Must be an administrator.");
//                    adminError.setTimestamp(new Date());
//                    sendMessageToPArticularUser(username, adminError);
//                    return;
//                }
//
//                //broadcast the notification to all currently connected users
//                broadcast(mapper.writeValueAsString(notification));
//
//                /**
//                 * For the broadcasting, save a copy of the broadcast to each UserNotifications object
//                 * so it can be accessed later for pastNotifications login and can be cleared properly
//                 * without interfering with other user's unseen broadcasts.
//                 */
//                //find all the UserNotifications
//                List<UserNotifications> allUserNotifications = userNotificationRepository.findAll();
//                //for each UserNotification object, make sure to save a copy of a broadcast
//                for (UserNotifications userNotif : allUserNotifications) {
//                    //find the username of the recipient and get their specific session
//                    String recipientUsername  = userNotif.getProfile().getPlayer().getUsername();
//                    Session recipientSession = usernameSessionMap.get(recipientUsername);
//                    //if the session is null or not open, the user is LOGGED OUT and gets a copy of the broadcast
//                    if (recipientSession == null || !recipientSession.isOpen()) {
//                        Notifications userCopy = new Notifications();
//                        userCopy.setType(notification.getType());
//                        userCopy.setMessage(notification.getMessage());
//                        userCopy.setFromUsername(notification.getFromUsername());
//                        userCopy.setToUsername(recipientUsername);
//                        userCopy.setTimestamp(notification.getTimestamp());
//                        userCopy.setUserNotifications(userNotif);
//                        userCopy.setRead(false);
//                        //save the copy to the repository to be pulled later per user
//                        notificationsRepository.save(userCopy);
//                    }
//                }
//                //log that the broadcast notification was saved for everyone
//                log.info("Broadcast notification saved for all users");
//                return;
//            }
//
//            /**
//             * For private notifications, fetch the user's specific information based on their Profile username.
//             * This will ultimately connect to the Friends system as well.
//             */
//            UserNotifications recipientNotifications = userNotificationRepository.findByProfile_Player_Username(notification.getToUsername());
//            //if the recipient doesn't have a UserNotifications object, log the error
//            if (recipientNotifications == null) {
//                log.error("Recipient notifications not found for user {}", notification.getToUsername());
//                return;
//            }
//
//            /**
//             * Set the specific users a UserNotification object based on the notifications already sent
//             */
//            notification.setUserNotifications(recipientNotifications);
//
//            /**
//             * Send the user their private notifications based on if they are logged in or not.
//             *
//             * Start by finding the specific user's session.
//             */
//            Session recipientSession = usernameSessionMap.get(notification.getToUsername());
//            //log the attempt to send the notification to the user for debugging purposes
//            log.info("Attempting to send to: {}, Session exists: {}, Session open: {}",
//                    notification.getToUsername(),
//                    recipientSession != null,
//                    recipientSession != null ? recipientSession.isOpen() : "N/A");
//            /*
//            If the session is not null and is open, log the notification and send it as normal since
//            they are marked as LOGGED IN.
//             */
//            if (recipientSession != null && recipientSession.isOpen()) {
//                //send the message to the particular user right away
//                sendMessageToPArticularUser(notification.getToUsername(), notification);
//                //mark it as ready so it doesn't resend later in pastNotifications
//                notification.setRead(true);
//                //log the sent notification and it's toUsername
//                log.info("Message sent to online user: {}", notification.getToUsername());
//            } else { //if the session is null or not open, the user is LOGGED OUT
//                //mark the notification as unread so it gets picked up in pastNotifications
//                notification.setRead(false);
//                //log that the user is offline and that the notification was saved for later
//                log.info("Recipient offline, saving as unread for: {}", notification.getToUsername());
//            }
//            //save the notification to the DB
//            notificationsRepository.save(notification);
//            //log that the notification was saved to the database
//            log.info("Notification saved to database for user: {}", notification.getToUsername());
//        } catch (Exception e) { //catch the error and log it is there is one
//            log.error("Failed to process message: {}", e.getMessage(), e);
//        }
//    }
//
//
//    /**
//     * This method is called upon an error with the websocket
//     *
//     * TAKEN FROM THE CHAT SERVER TUTORIAL
//     *
//     * @param session
//     * @param error
//     * @throws IOException
//     */
//    @OnError
//    public void onError(Session session, Throwable error) throws IOException {
//        //find the username associated with the error and log the error
//        String username = sessionUsernameMap.get(session);
//        log.info("[onError] " + username + ": " + error.getMessage());
//    }
//
//    /**
//     * Sends a notification to a specific user. This function takes in the case, or type, or
//     * a Notification and creates a generic string for it unless if it is a broadcast notification.
//     *
//     * If it is not a friend related message, it keeps the space to let the user
//     * make their own message.
//     *
//     * DEVELOPED FROM THE CHAT SERVER TUTORIAL
//     *
//     * @param username The username of the recipient.
//     * @param notification  The notification to be sent.
//     */
//    private void sendMessageToPArticularUser(String username, Notifications notification) {
//        //get the session for the user
//        Session session = usernameSessionMap.get(username);
//        //if the session doesn't exist
//        if (session == null || !session.isOpen()) {
//            //log the error and the username
//            log.warn("[Notification Warning] No active session found or session closed for '{}'.", username);
//            return;
//        }
//        //try to send a generic message for the notification type
//        try {
//            //create a new mapper object
//            ObjectMapper mapper = new ObjectMapper();
//            //ensure timestamp is never null
//            if (notification.getTimestamp() == null) {
//                notification.setTimestamp(new Date());
//            }
//
//            //build the generic messages based on certain NotificationTypes
//            switch (notification.getType()) {
//                case FRIEND_REQUEST:
//                    notification.setMessage(notification.getFromUsername() + " sent a friend request! Would you like to accept?");
//                    break;
//                case FRIEND_ACCEPT:
//                    notification.setMessage(notification.getFromUsername() + " accepted your friend request!");
//                    break;
//                case FRIEND_REJECT:
//                    notification.setMessage(notification.getFromUsername() + " rejected your friend request!");
//                    break;
//                case SERVER_MESSAGE:
//                    //the system continues after a server message unless if the server is force quit
//                case ADMIN_BROADCAST:
//                    //message is kept as is
//                    break;
//                default:
//                    //if the notification doesn't contain a type, it has a generic message
//                    notification.setMessage("You have a new notification!");
//            }
//            //write the notification message as a string
//            String jsonMessage  = mapper.writeValueAsString(notification);
//            //send the notification to the user's session so they recieve it
//            session.getBasicRemote().sendText(jsonMessage);
//            //log the notification being sent
//            log.info("[Notification Sent] To: {}, Message: {}", username, notification.getMessage());
//        } catch (IOException e) { //if there is an error sending it, log the error
//            log.error("[Notification Exception] Failed to send to {}: {}", username, e.getMessage());
//        }
//    }
//
//    /**
//     * Broadcasts a message to all users in the server.
//     *
//     * TAKEN FROM CHATSERVER TUTORIAL
//     *
//     * @param message The message to be broadcasted to all users.
//     */
//    private void broadcast(String message) {
//        //for each session and the user involved
//        sessionUsernameMap.forEach((session, username) -> {
//            //try to send the notification or log an error
//            try {
//                session.getBasicRemote().sendText(message);
//            } catch (IOException e) {
//                log.info("[Broadcast Exception] " + e.getMessage());
//            }
//        });
//    }
//
//    /**
//     * Implementation for storing and giving out past notifications for logged out Users
//     *
//     * The idea would be that any messages sent to the user when not in the session will be stored in a list
//     * or an array which would be sent to them onOpen
//     *
//     * @param username The username of the person recieving past notifications
//     */
//    private void sendPastNotifications(String username) throws JsonProcessingException {
//        //create a new mapper object to read strings
//        ObjectMapper mapper = new ObjectMapper();
//
//        //find all the specific UserNotifications for the user recieving notifications
//        UserNotifications recieverNotifications = userNotificationRepository.findByProfile_Player_Username(username);
//        //fetch private messages that haven't been sent via repository methods
//        List<Notifications> pastPrivate = notificationsRepository.findUnreadByUsername(username);
//        //fetch all admin broadcasts that have not been seen via repository methods
//        List<Notifications> broadcasts = notificationsRepository.findByToUsernameAndTypeAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);
//
//        //find the session associated with this user and check if it exists
//        Session session = usernameSessionMap.get(username);
//        if (session == null || !session.isOpen()) return;
//
//        //remove duplicate notifications based on the timestamp and contents
//        Set<String> seenBroadcasts = new HashSet<>();
//        List<Notifications> uniqueBroadcasts = new ArrayList<>();
//        for (Notifications n : broadcasts) {
//            String key = n.getMessage() + "|" + n.getTimestamp();
//            if (!seenBroadcasts.contains(key)) {
//                seenBroadcasts.add(key);
//                uniqueBroadcasts.add(n);
//            }
//        }
//
//        /*
//        This section sends the user a message as a SERVER_MESSAGE to tell the user how many
//        notifications they recieved while they were logged out.
//         */
//        Notifications unreadCount = new Notifications();
//        unreadCount.setType(NotificationsType.SERVER_MESSAGE);
//        //gets the total unread count for all notifications, both private and broadcast
//        unreadCount.setMessage(pastPrivate.size() + broadcasts.size() + " unread notification(s).");
//        if (unreadCount.getTimestamp() == null) unreadCount.setTimestamp(new Date());
//        //set the users UserNotifications
//        unreadCount.setUserNotifications(recieverNotifications);
//        //send the user their notification pending count
//        sendMessageToPArticularUser(username, unreadCount);
//
//        /*
//        Send the unread private notifications first
//         */
//        for (Notifications n : pastPrivate) {
//            try {
//                //do not overwrite the original timestamp
//                sendMessageToPArticularUser(username, n);
//                //mark as sent in database
//                n.setRead(true);
//                //save in the database
//                notificationsRepository.save(n);
//            } catch (Exception e) { //catch the error if applicable
//                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
//            }
//        }
//
//        /*
//        Send the admin broadcasts second.
//        Mark them as read within the UserNotifications connection so it can clear for the User.
//         */
//        for (Notifications n : broadcasts) {
//            try {
//                //do not overwrite the original timestamp
//                sendMessageToPArticularUser(username, n);
//                //mark the notification as read
//                n.setRead(true);
//                //save the notification to the repository
//                notificationsRepository.save(n);
//            } catch (Exception e) { //catch the error if applicable
//                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
//            }
//        }
//    }
}

