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
 * @Date: 11/06/2025
 *
 * In NotificationServer you will find the general groundwork for a simple version of Notifications implement.
 *
 * The various methods are defined: OnOpen, OnMessage, OnError, OnClose. These each contain a general ground-work with
 * OnMessage being the most complex since it takes care of sending all types and handling Notifications.
 *
 * There are also various helper methods for this server as well which are at the end of the file.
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
        //create a new ObjectMapper object
        ObjectMapper mapper = new ObjectMapper();

        /*
        Try to send a Notifications object as it is needed. If it fails, catch the exception.
         */
        try {
            /*
            The mapper derives the NotificationDTO object via input and maps it using the class outline.
             */
            NotificationDTO notificationDTO = mapper.readValue(message, NotificationDTO.class);

            /*
            Clearing Notifications:
            If the DTO is a CLEAR_NOTIFICATIONS type sent to the backend, it will use the
            clearAllNotifications helper function to clear all unread Notifications
             */
            if (notificationDTO.getType().equals(NotificationsType.CLEAR_NOTIFICATIONS)) {
                clearAllNotifications(username);
                return;
            }

            /*
            Clearing Single Notification:
            If the DTO is a CLEAR_SINGLE_NOTIFICATION type sent to the backend, it will use the
            clearSingleNotification helper function to clear the singular unread Notification
             */
            if (notificationDTO.getType().equals(NotificationsType.CLEAR_SINGLE_NOTIFICATION)) {
                clearSingleNotification(notificationDTO.getId(), username);
            }


            /*
            Sending Admin Broadcasts:
            We check if the sender is an admin type via their sender profile object and then let them send a
            specific broadcast if they are an admin type. If not, we send them an error notification.
             */
            if (notificationDTO.getType().equals(NotificationsType.ADMIN_BROADCAST)) {
                //get the sender's profile
                Profile senderProfile = profileRepository.findByPlayer_Username(notificationDTO.getFromUsername());
                //using the checkSenderAdmin helper function, if they are not an admin, send an error notification
                if (!checkSenderAdmin(senderProfile)){
                    Notifications notifications = sendErrorNotification(senderProfile.getPlayer().getUsername());
                    notifications.setMessage("Cannot send a broadcast due to not being an admin");
                    notifications.setToUsername(senderProfile.getPlayer().getUsername());
                    sendMessageToPArticularUser(senderProfile.getPlayer().getUsername(), notifications);
                    return;
                }
                /*
                If the user is an admin, broadcast the message to all users via the broadcast helper function
                 */
                broadcast(notificationDTO.getMessage());
                return;
            }

            /*
            Find the Receiever user's UserNotifications:
            We use the UserNotificationRepository to find the user's notifications via their username. We also
            check if the container is null, and if so, we send a warning to the log and exit.
             */
            UserNotifications recipientContainer = userNotificationRepository.findByProfile_Player_Username(notificationDTO.getToUsername());
            if (recipientContainer == null) {
                log.warn("No UserNotifications found for username '{}'",  notificationDTO.getToUsername());
                return;
            }

            /*
            Map the DTO back to the Notifications entity to send Notifications objects to the users
             */
            Notifications notification = new Notifications();
            notification.setToUsername(notificationDTO.getToUsername());
            notification.setFromUsername(notificationDTO.getFromUsername());
            notification.setMessage(notificationDTO.getMessage());
            notification.setType(notificationDTO.getType());
            notification.setTimestamp(notificationDTO.getTimestamp() != null ? notificationDTO.getTimestamp() : new Date());
            notification.setRead(false);
            /*
            Set the notification object to the specific user's UserNotifications
             */
            notification.setUserNotifications(recipientContainer);

            /*
            Sending Private Notifications:
            We find the from and to user's Profile objects to verify they (a) exist and (b) so we can assign
            them their proper Ids. This is commonly used for our Friends structuring and processes.
             */
            //find both the fromProfile and toProfile using ProfileRepository functions
            Profile fromProfile = profileRepository.findByPlayer_Username(notificationDTO.getFromUsername());
            Profile toProfile = profileRepository.findByPlayer_Username(notificationDTO.getToUsername());
            /*
            If either of the profiles are null, return a log warning to the console with the specific username
            but do not terminate the process. Make sure the Notifications object sends.
             */
            if (fromProfile == null) {
                log.warn("No profile found for sender '{}'", notificationDTO.getFromUsername());
            }
            if (toProfile == null) {
                log.warn("No profile found for recipient '{}'", notificationDTO.getToUsername());
            }
            /*
            If the Profiles do exist, set the fromId or toId based on the profile given.
            This ensures that the Id objects are included in the sent Notifications object to
            the users for their Friendship structures (which are apart of the private notifications).
             */
            if (fromProfile != null) {
                notification.setFromUserId(fromProfile.getPlayer().getId());
            }
            if (toProfile != null) {
                notification.setToUserId(toProfile.getPlayer().getId());
            }

            /*
            Make sure that the user's session exists and is open so we make sure the user is online.
            If the user is not online, we just save the Notifications object which will be found later when
            the user opens their PastNotifications.
             */
            Session recipientSession = usernameSessionMap.get(notification.getToUsername());
            //if the users session exists and is open
            if (recipientSession != null && recipientSession.isOpen()) {
                //send the message to the user with the updated id parameters and log the sending
                sendMessageToPArticularUser(notification.getToUsername(), notification);
                log.info("Notification IDs set: fromUserId={}, toUserId={}", notification.getFromUserId(), notification.getToUserId());

            }
            //save the notification to the repository in the event of a user being online or offline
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
     * VARIOUS HELPERS FOR NOTIFICATIONS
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

            /*
            We build the generic messages for each Notifications object by finding it's type and seeing the
            specific message for said Notifications object. Both SERVER_MESSAGE and ADMIN_BROADCASTs messages are
            kept as the user inputted messages since they are the two types that accept unique messages.
             */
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
                case CLEAR_NOTIFICATIONS:
                    return;
                case CLEAR_SINGLE_NOTIFICATION:
                    return;
                default:
                    return;
            }

            /*
            We convert the Notifications object into a NotificationsDTO in order to make sure there are no lazy loading
            issues. This would cause a proxy error so, therefore we make sure everything is put together.
             */
            NotificationDTO notificationDTO = NotificationDTO.fromEntity(notification);

            //write the notification message as a string
            String jsonMessage  = mapper.writeValueAsString(notificationDTO);
            //send the notification to the user's session
            session.getBasicRemote().sendText(jsonMessage);
            //log the notification being sent
            log.info("[Notification Sent] To: {}, Message: {}", username, notificationDTO.getMessage());
        } catch (IOException e) {
            //if there is an error, log the error and the exception
            log.error("[Notification Exception] Failed to send to {}: {}", username, e.getMessage());
        }
    }

    // ---------------------------
    // Broadcasting the messages
    // ---------------------------
    /**
     * Broadcasts a message to all users in the server.
     *
     * In order for their to be user specific message clearing for broadcasts, we make a copy of each broadcast
     * to each UserNotifications object found in every session via their username. This makes it so each
     * person has a specific copy that they may clear or delete so the read field isn't updated for the public
     * eye.
     *
     * @param message The message to be broadcasted to all users.
     */
    private void broadcast(String message) throws IOException {
        // Fetch ALL UserNotifications with their relationships eagerly loaded
        List<UserNotifications> allUserNotifications = userNotificationRepository.findAllWithProfileAndPlayer();

        for (UserNotifications userNotifications : allUserNotifications) {
            try {
                // Make sure Profile and Player are loaded
                if (userNotifications.getProfile() == null ||
                        userNotifications.getProfile().getPlayer() == null) {
                    log.warn("[Broadcast] Skipping UserNotifications with null profile/player: {}",
                            userNotifications.getId());
                    continue;
                }

                String username = userNotifications.getProfile().getPlayer().getUsername();

                // Create broadcast copy for this user
                Notifications broadcastCopy = new Notifications();
                broadcastCopy.setUserNotifications(userNotifications);
                broadcastCopy.setType(NotificationsType.ADMIN_BROADCAST);
                broadcastCopy.setMessage(message);
                broadcastCopy.setTimestamp(new Date());
                broadcastCopy.setFromUsername("ADMIN");
                broadcastCopy.setToUsername(username);
                broadcastCopy.setRead(false);

                // Save the notification to database
                notificationsRepository.save(broadcastCopy);
                log.info("[Broadcast] Saved broadcast for user: {}", username);

                // Send to user if they're currently online
                Session session = usernameSessionMap.get(username);
                if (session != null && session.isOpen()) {
                    sendMessageToPArticularUser(username, broadcastCopy);
                    log.info("[Broadcast] Sent live broadcast to online user: {}", username);
                } else {
                    log.info("[Broadcast] User {} is offline, will receive on next login", username);
                }
            } catch (Exception e) {
                log.error("[Broadcast Exception] Failed to broadcast to user: {}", e.getMessage(), e);
            }
        }

        log.info("[Broadcast] Completed broadcasting message to all users");
    }

    // ------------------------------------
    // Sending Past Notifications to Users
    // ------------------------------------
    /**
     * Implementation for storing and giving out past notifications for logged-out Users
     *
     * The idea would be that any messages sent to the user when not in the session will be stored in a list
     * or an array which would be sent to them onOpen
     */
    private void sendPastNotifications(String username) throws JsonProcessingException {
        //create a new mapper object to read strings
        ObjectMapper mapper = new ObjectMapper();

        /*
        Find the specific UserNotifications container for the user opening the server.
        If the container is null, warn the console and exit the system.
         */
        UserNotifications container = userNotificationRepository.findByProfile_Player_Username(username);
        if (container == null) {
            log.warn("No UserNotifications found for '{}'.", username);
            return;
        }

        /*
        Get the UserNotifications that exclude the ADMIN_BROADCAST type, therefore being unread private
        notifications.
         */
        List<Notifications> pastPrivate = notificationsRepository
                .findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
        /*
        Get the UserNotifications that are ONLY ADMIN_BROADCAST and unread.
         */
        List<Notifications> unreadBroadcasts = notificationsRepository
                .findByUserNotificationsAndTypeAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);

        //find the session for the user and return if it is null or unopened
        Session session = usernameSessionMap.get(username);
        if (session == null || !session.isOpen()) return;

        /*
        Send the user's total unread count in the form of a helper function with the total
        unread notifications as the message.
         */
        Notifications unreadCount = sendUnreadCount(username);
        unreadCount.setMessage(pastPrivate.size() + unreadBroadcasts.size() + " unread notification(s).");
        sendMessageToPArticularUser(username, unreadCount);

        /*
        Send the private notifications first. For each notification, just send a DM.
        We do not mark as read in this situation due to the User needing to manually clear
        their Notifications in their Profile list.
        If it fails, log the error and the message.
         */
        for (Notifications n : pastPrivate) {
            try {
                sendMessageToPArticularUser(username, n);
            } catch (Exception e) {
                log.error("Failed to send private notification to {}: {}", username, e.getMessage());
            }
        }

        /*
        Send unread broadcasts second. For each broadcast in the list of the users unread, DM it to them
        and still do not mark as read since the user must manually clear them
        If it fails, log the error and the message with it.
         */
        for (Notifications n : unreadBroadcasts) {
            try {
                sendMessageToPArticularUser(username, n);
            } catch (Exception e) {
                log.error("Failed to send broadcast notification to {}: {}", username, e.getMessage());
            }
        }
    }

    // --------------------------------------
    // Sending generic welcome message onOpen
    // --------------------------------------
    /**
     * Helper method for greeting Notification seen in OnOpen.
     *
     * This welcome message introduces the past notifications population by giving the user a fun
     * message about seeing the messages they missed while they were gone.
     */
    private void welcomeMessage(String username){
        Notifications n = new Notifications();
        n.setType(NotificationsType.SERVER_MESSAGE);
        n.setToUsername(username);
        n.setMessage("Let's see if you have any messages from while you were gone!");
        sendMessageToPArticularUser(username, n);
    }

    // ----------------------------
    // Clearing all Notifications
    // ----------------------------
    /**
     * Helper method for clearing all notifications
     */
    private void clearAllNotifications(String username){
        /*
        Find the specific users UserNotifications container. If the container doesn't exist (null),
        return and exit the application.
         */
        UserNotifications container = userNotificationRepository.findByProfile_Player_Username(username);
        if (container == null){
            return;
        }

        /*
        Clear all unread private notifications. This is found by pulling the UserNotifications, sorting by anything
        that is NOT an ADMIN_BROADCAST and unread.
        Each is set as read, which clears the notification from their populating UserNotifications object upon
        onOpen. Then we save the notification to the DB so the notification doesn't continue to populate.
         */
        List<Notifications> unreadPrivate = notificationsRepository
                .findByUserNotificationsAndTypeNotAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
        for (Notifications n : unreadPrivate) {
            n.setRead(true);
            notificationsRepository.save(n);
        }

        /*
        Clear all unread broadcast notifications. This is found by pulling the UserNotifications, sorting by only
        ADMIN_BROADCAST and unread.
        Each is set as read and then saved to the DB to prevent repopulation.
         */
        List<Notifications> unreadBroadcasts = notificationsRepository
                .findByUserNotificationsAndTypeAndReadFalse(container, NotificationsType.ADMIN_BROADCAST);
        for (Notifications n : unreadBroadcasts) {
            n.setRead(true);
            notificationsRepository.save(n);
        }

        /*
        Send the user a confirmation Notifications object that all their notifications are cleared.
         */
        Notifications confirmation = sendConfirmationNotification(username);
        confirmation.setMessage("All notifications cleared");
        sendMessageToPArticularUser(username, confirmation);

        //log that all the notifications were cleared for a specific user
        log.info("All notifications cleared for user {}",username);
    }

    // -------------------------------
    // Clearing a single notification
    // -------------------------------
    /**
     * For clearSingleNotification, we take in a specific Notifications Id object and the username associated
     * with the cleared notification.
     * The username is needed to verify that it if that certain user's notification so they aren't deleting other
     * people's notifications in case of a mis-population.
     *
     * We first by the notification and make sure it exists. If it doesn't exist, we send a error notification back.
     * We then get the target notification and verify the proper username's are there. If the usernames don't match
     * we send a error notification back stating so. If all else works, we clear the notification by marking it as read
     * and then sending the user a confirmation notification back.
     *
     * @param notificationId
     * @param username
     */
    private void clearSingleNotification(Long notificationId, String username){
        /*
        Find the notification that is being requested to be deleted. If the notification doesn't exist
        send a error notification to the user that the Notification is not found.
         */
        Optional<Notifications> optNotification = notificationsRepository.findById(notificationId);
        if (optNotification.isEmpty()){
            Notifications n = sendErrorNotification(username);
            n.setMessage("Notification not found");
            sendMessageToPArticularUser(username, n);
            return;
        }

        /*
        Find the target notification and make sure it belongs to the user who called for the clear.
        If the username's don't match, send an error notification to the user that states they don't have
        the specific permission. Then, return to exit the process.
         */
        Notifications target = optNotification.get();
        if (!username.equals(target.getToUsername())){
            Notifications n = sendErrorNotification(username);
            n.setMessage("You do not have permission to clear this notification");
            sendMessageToPArticularUser(username, n);
            return;
        }

        /*
        If the target exists and the usernames match, set the target as read and then send a confirmation
        notification to the user that their notification cleared. Log to the console when the notification
        is cleared for the specific user.
         */
        target.setRead(true);
        Notifications confirmation = sendConfirmationNotification(username);
        confirmation.setMessage("Notification cleared");
        notificationsRepository.save(target);
        sendMessageToPArticularUser(username, confirmation);
        log.info("Notification {} cleared for user {}", notificationId, username);
    }

    // ---------------------------
    // Send a error notification
    // ---------------------------

    /**
     * sendErrorNotification sends a type notification as a SERVER_MESSSAGE in order to hand out errors to
     * users across their notifications interface.
     *
     * @param username
     * @return
     */
    private Notifications sendErrorNotification(String username){
        Notifications error = new Notifications();
        error.setType(NotificationsType.SERVER_MESSAGE);
        error.setToUsername(username);
        error.setTimestamp(new Date());
        return error;
    }

    // -------------------------------
    // Send confirmation notification
    // -------------------------------

    /**
     * sendConfirmationNotification makes a new Notifications object as a SERVER_MESSAGE
     *
     * @param username
     * @return
     */
    private Notifications sendConfirmationNotification(String username){
        Notifications confirmation = new Notifications();
        confirmation.setType(NotificationsType.SERVER_MESSAGE);
        confirmation.setToUsername(username);
        confirmation.setTimestamp(new Date());
        return confirmation;
    }

    // ------------------------------
    // Check if the sender is Admin
    // ------------------------------
    /**
     * checkSenderAdmin checks via the profile trying to send a broadcast
     *
     * @param profile
     * @return
     */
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

    // -------------------------------
    // Send unread count Notification
    // --------------------------------

    /**
     * sendUnreadCount creates a new SERVER_MESSAGE notification to help send a welcome message
     * @param username
     * @return
     */
    private Notifications sendUnreadCount(String username){
        Notifications unread = new Notifications();
        unread.setType(NotificationsType.SERVER_MESSAGE);
        unread.setToUsername(username);
        unread.setTimestamp(new Date());
        return unread;
    }
}

