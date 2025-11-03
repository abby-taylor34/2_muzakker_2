package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version finished)
 *
 * NotificationsService processes and sends out the various Notifications that are send to it. Such as in the
 * NotificationsServer which defines and sends out processing calls for certain Notifications objects based on
 * their type and functioning.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationsService {
    /*
    Define the various templates, repositories, and registries needed for NotificationsService.
    The SimpUserRegistry is used to check is the user is online in some instances via a helper function.
     */
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final NotificationsRepository notificationsRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpUserRegistry simpUserRegistry;

    /*
    Using the notification executor, process the friend request via the Notifications object and log it
    asynchronously. This is sent as a direct notification and uses processDirectNotification to
    send out the notification to the user needed. We also set the type to be a friend request.
     */
    @Async("notificationExecutor")
    public void processFriendRequest(Notifications notification){
        log.info("Processing friend request: {} -> {}", notification.getFromUsername(), notification.getToUsername());
        /**
         * WITHIN THIS: for our Friends structure, this is where I would process the Friend Request functioning for
         * Friends.
         */
        processDirectNotification(notification, NotificationsType.FRIEND_REQUEST);
    }

    /*
    Using the notification executor, process the friend acceptance via the Notifications object and log it
    asynchronously. This is sent via a direct notification and uses processDirectNotification to send the
    object and set the type to be a friend accept.
     */
    @Async("notificationExecutor")
    public void processFriendAccept(Notifications notification){
        log.info("Processing friend accept: {} -> {}", notification.getFromUsername(), notification.getToUsername());
        /**
         * WITHIN THIS: for our Friends structure, this is where I would process the Friend accept functioning.
         */
        processDirectNotification(notification, NotificationsType.FRIEND_ACCEPT);
    }

    /*
    Using the notification executor, process the friend rejection via the Notifications object and log it
    asynchronously. This is sent via a direct notification and uses processDirectNotification to send
    the object and set the type to be a friend rejection.
     */
    @Async("notificationExecutor")
    public void processFriendReject(Notifications notification){
        log.info("Processing friend reject: {} -> {}", notification.getFromUsername(), notification.getToUsername());
        /**
         * WITHIN THIS: for our Friends structure, this is where I would process the Friend accept functioning
         */
        processDirectNotification(notification, NotificationsType.FRIEND_REJECT);
    }

    /*
    Using the notification executor, process the broadcast via the Notifications object and log it asynchronously.
    Within this function, we handle the actual sending of the broadcast via the /topic/broadcasts queue that
    users subscribe to upon connecting. We also create a copy for each user, so that offline users can save their
    broadcast for when they log back in and so users can clear their specific broadcast copy, not everyones.
     */
    @Async("notificationExecutor")
    public void processBroadcast(Notifications notification){
        //log that the broadcast is being processed
        log.info("Processing broadcast: {}", notification.getFromUsername());
        //try to send the broadcast and create copies
        try{
            //make sure the timestamp is never null
            if (notification.getTimestamp() == null){
                notification.setTimestamp(new Date());
            }
            //set the notification type to be an broadcast
            notification.setType(NotificationsType.ADMIN_BROADCAST);

            //send to all currently connected users
            simpMessagingTemplate.convertAndSend("/topic/broadcasts", notification);
            log.info("Broadcast sent to all connected users");

            //find all the UserNotifications objects
            List<UserNotifications> allUserNotifications = userNotificationRepository.findAll();
            //create a saved count for logged
            int savedCount = 0;
            //for each UserNotifications object in allUserNotifications
            for (UserNotifications userNotification : allUserNotifications) {
                //get the recipient username
                String recipientUsername = userNotification.getProfile().getPlayer().getUsername();
                //create an individual copy for each user
                Notifications userCopy = new Notifications();
                userCopy.setType(notification.getType());
                userCopy.setMessage(notification.getMessage());
                userCopy.setFromUsername(notification.getFromUsername());
                userCopy.setToUsername(recipientUsername);
                userCopy.setTimestamp(notification.getTimestamp());
                userCopy.setUserNotifications(userNotification);
                //set the copies read to false since the user must CLEAR their notifications to set the broadcast to read
                userCopy.setRead(false);
                //save the user copies
                notificationsRepository.save(userCopy);
                //increment the savedCount for logging
                savedCount++;
            }
            //log that the broadcast was saved for the users
            log.info("Broadcast saved for {} users (including offline)",  savedCount);
        } catch (Exception e) {
            //if it fails, log the error
            log.error("Failed to process broadcast: {}", e.getMessage(), e);
        }
    }

    /*
    Using the notificationExecutor, process the clear notifications process by taking in the username.
    This uses the clearNotifications helper method defined later.
     */
    @Async("notificationExecutor")
    public void processClearNotifications(String username){
        //log that we are processing the clear
        log.info("Clearing notifications for user: {}", username);
        //try to clear the notifications
        try{
            //find the specific user's UserNotifications list
            UserNotifications userNotifications = userNotificationRepository.findByProfile_Player_Username(username);
            //if the UserNotifications doesn't exist, the user is not found
            if (userNotifications == null){
                log.warn("User not found when clearing notifications: {}", username);
                return;
            }

            //user the clearNotifications() helper method within UserNotifications to clear them and save it to the repository
            userNotifications.clearNotifications();
            userNotificationRepository.save(userNotifications);

            //send the user a confirmation Notifications object as a server message
            Notifications confirmation = new Notifications();
            confirmation.setType(NotificationsType.SERVER_MESSAGE);
            confirmation.setMessage("All notifications cleared");
            confirmation.setTimestamp(new Date());

            //send the confirmation notification to the user subscribed to /queue/notifications and log the clear
            simpMessagingTemplate.convertAndSendToUser(username,"/queue/notifications", confirmation);
            log.info("Cleared notifications for user: {}", username);
        } catch (Exception e) {
            //if it fails, log the error
            log.error("Failed to process clear notifications for user: {}, {}", username, e.getMessage());
        }
    }

    /*

     */
    private void processDirectNotification(Notifications notification, NotificationsType type){
        try{
            if (notification.getTimestamp() == null){
                notification.setTimestamp(new Date());
            }
            notification.setType(type);

            //find the recipient
            UserNotifications recipientNotifications = userNotificationRepository.findByProfile_Player_Username(notification.getToUsername());
            if (recipientNotifications == null){
                log.error("Recipient not found: {}", notification.getToUsername());
                return;
            }

            notification.setUserNotifications(recipientNotifications);

            boolean isOnline = isUserOnline(notification.getToUsername());

            if (isOnline){
                try{
                    simpMessagingTemplate.convertAndSendToUser(notification.getToUsername(),"/queue/notifications", notification);
                    notification.setRead(false); //not read yet, just delivered
                    log.info("Notification delivered to online user: {}", notification.getToUsername());
                } catch(Exception e){
                    log.error("Failed to send to user {}: {}", notification.getToUsername(), e.getMessage());
                    notification.setRead(false);
                }
            } else{
                notification.setRead(false);
                log.info("User offline, notification saved for: {}", notification.getToUsername());
            }

            notificationsRepository.save(notification);
        } catch (Exception e){
            log.error("Failed to process notification: {}", e.getMessage());
        }
    }

    private boolean isUserOnline(String username){
        SimpUser user = simpUserRegistry.getUser(username);
        boolean isOnline = user != null && !user.getSessions().isEmpty();

        log.info("Checking is {} is online: {}", username, isOnline);

        Set<SimpUser> users = simpUserRegistry.getUsers();
        log.info("Currently connected users: {}", users.stream().map(SimpUser::getName).collect(Collectors.toList()));

        return isOnline;
    }

    public void processDirectNotificationString(String username, String msg){
        log.info("Sending {} to {}", username, msg);
        simpMessagingTemplate.convertAndSendToUser(username,"/queue/notifications", msg);
    }
}
