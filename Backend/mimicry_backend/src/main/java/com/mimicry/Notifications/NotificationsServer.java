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
 * @Date: 11/03/2025 (lastest version finished)
 *
 * In NotificationServer you will find the general groundwork for the NotificationWebsocket implementation.
 *
 * To run this application, please "mvn clean install"-ation in the terminal and then run the MimicryMain application.
 * From there, the test HTML is static which means you can search it up using http://localhost:8080/index.html in your
 * browser of choice after you get the WebSocket running.
 *
 * In index.html, you will enter a username and then if it connects properly, a dropdown will come with a recipient username
 * and type of notification box. For a user that is an admin status (test5), they can select the admin broadcast type and
 * type/send a broadcast in the system. All other (test6 and test7) are just USER type, so they can only send Friends stuff
 * back and forth.
 *
 * We also have a past notification print system implemented and a clearing notification systems. All thoughts and ideas
 * for each aspect of the websocket are in the code's comments.
 */
@Controller
@Slf4j
@RequiredArgsConstructor
public class NotificationsServer {
    /*
    Create all service and repository needed for the NotificationsServer.
    We use the SimpMessagingTemplate for converting and sending messages to users.
     */
    private final NotificationsService notificationsService;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    /*
    Send a Friend request Notification to the user specified from the user sending it.
    sendFriendRequest takes in the Notifications object and the header from the client-side code.
    This header declares and contains the username of the user sending the Notifications object.
     */
    @MessageMapping("/sendFriendRequest")
    public void sendFriendRequest(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        //find the username of the user with the helper method defined later and log it
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend request from {} to {}", sessionUsername, notifications.getToUsername());

        //verify the sender matches the session user (for security reasons)
        if (!sessionUsername.equals(notifications.getFromUsername())) {
            //if it doesn't match, make sure to warn the server and then process a error notification to the user
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }
        //process asynchronously
        notificationsService.processFriendRequest(notifications);
    }

    /*
    Send a Friend acceptance Notification to the user defined in the Notifications object.
    sendFriendAccept takes in a Notifications object that is parsed in the NotificationsService called. It also takes
    in a header which is where the username of the sender is defined and derived from.
     */
    @MessageMapping("/sendFriendAccept")
    public void sendFriendAccept(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        //find the session username using the helper method defined later and log it
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend accept from {} to {}", sessionUsername, notifications.getToUsername());

        //if the session username doesn't equal the notifications fromUsername (for security reasons)
        if (!sessionUsername.equals(notifications.getFromUsername())) {
            //log the warning to the server and send a error Notification to the user
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }
        //process asynchronously
        notificationsService.processFriendAccept(notifications);
    }

    /*
    Sending a Friend rejection Notification to the specified user.
    sendFriendReject takes in a Notifications object and a header where the fromUsername (username) is defined
    and can be derived from.
     */
    @MessageMapping("/sendFriendReject")
    public void sendFriendReject(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        //find the username using the helper method defined later and log it
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received friend reject from {} to {}", sessionUsername, notifications.getToUsername());

        //if the session username doesn't equal the fromUsername (for security reasons)
        if (!sessionUsername.equals(notifications.getFromUsername())) {
            //log the warning to the server and send an error message to the user
            log.warn("Username mismatch: session={}, payload={}", sessionUsername, notifications.getFromUsername());
            sendErrorToUser(sessionUsername, "Invalid request: username mismatch");
            return;
        }
        //process asynchronously
        notificationsService.processFriendReject(notifications);
    }

    /*
    Sending a broadcast message to all users that are ONLINE. We create a copy for each user defined in the server
    that contains a Profile and send it to them if they are ONLINE and save for if they are OFFLINE in their UserNotifications.
    That is processed in NotificationsService.

    sendBroadcast takes in a Notifications object and derives the username from the header also defined in the parameters.
     */
    @MessageMapping("/sendBroadcast")
    public void sendBroadcast(@Payload Notifications notifications, SimpMessageHeaderAccessor headerAccessor) {
        //find the username from the helper method defined later and log it
        String sessionUsername = getSessionUsername(headerAccessor);
        log.info("Received broadcast from {}", sessionUsername);

        //inherently verifies the sender by finding their profile and making sure they can send the notifications
        UserNotifications senderNotifications = userNotificationRepository.findByProfile_Player_Username(sessionUsername);
        if (senderNotifications == null) {
            //log the error and send the error to the user if they do not exist in the server
            log.error("Sender not found {}", sessionUsername);
            sendErrorToUser(sessionUsername, "User not found");
            return;
        }

        /*
        Find the boolean object for if the user is as ADMIN UserType.
        This is found by comparing the type of player derived from their profile and comparing it against
        the type.
        IN PROFILE: player is defined as a User object so that is how we find the type defined in User.
         */
        boolean isAdmin = senderNotifications.getProfile().getPlayer().getType() == UserType.ADMIN;
        //if the user is not an admin
        if (!isAdmin){
            //log the warning to the server and send an error notification to the user
            log.warn("Non-admin user {} attempted to send a broadcast", sessionUsername);
            sendErrorToUser(sessionUsername, "Permission denied: admin use only");
            return;
        }

        /*
        Set the from username using the sessionUsername. Then process the broadcast in the
        NotificationsService.
         */
        notifications.setFromUsername(sessionUsername);
        notificationsService.processBroadcast(notifications);
    }

    /*
    For clearing notifications, we find the username and process the function in NotificationsService.
    clearNotifications only takes in the header to derive the username from.
     */
    @MessageMapping("/clearNotifications")
    public void clearNotifications(SimpMessageHeaderAccessor headerAccessor) {
        //find the username using the helper method defined later
        String sessionUsername = getSessionUsername(headerAccessor);
        //log the clearing notifications function and process it within NotificationsService
        log.info("Clearing notifications for {}", sessionUsername);
        notificationsService.processClearNotifications(sessionUsername);
    }

    /*
    For clearing singular notifications via a X button on the frontend code.
    clearSingleNotification takes in the notificationId and the header to find the username of the user it is being deleted
    for. It calls a processClearSingleNotification in NotificationsService to properly delete the object.
     */
    @MessageMapping("/clearSingleNotification")
    public void clearSingleNotification(@Payload Long notificationId, SimpMessageHeaderAccessor headerAccessor) {
        //find the username of the session via the header and log it
        String username = getSessionUsername(headerAccessor);
        log.info("Clearing notification {} for user {}", notificationId, username);
        //processClearSingleNotification via the NotificationsService helper method
        notificationsService.processClearSingleNotification(username, notificationId);
    }

    /**
     * Below are various helper methods for finding usernames and sending errors.
     */

    /*
    Get the username from the session's header
     */
    private String getSessionUsername(SimpMessageHeaderAccessor headerAccessor) {
        //find the session attributes from the header
        Map<String, Object> attrs = headerAccessor.getSessionAttributes();
        //if the attributes don't exist or don't contain a username
        if (attrs == null || !attrs.containsKey("username")){
            //log the warning and null the function
            log.warn("Session has no username attribute!");
            return null;
        }
        //otherwise, get the username from the header and return it as a String object
        return (String) attrs.get("username");
    }
    /*
    Send the error Notifications object to the user. Each error has it's own error message
    which is inputted into the function as well as the recipient username.
     */
    private void sendErrorToUser(String username, String errorMessage){
        //create a new Notifications object for the error
        Notifications errorNotif = new Notifications();
        //set the type to be ERROR
        errorNotif.setType(NotificationsType.ERROR);
        //set the message
        errorNotif.setMessage(errorMessage);
        //convert and send the error to the user on the specified errors queue
        simpMessagingTemplate.convertAndSendToUser(username, "/queue/errors", errorNotif);
    }
}

