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

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationsService {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final NotificationsRepository notificationsRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpUserRegistry simpUserRegistry; //to check if the user is online in some instances

    @Async("notificationExecutor")
    public void processFriendRequest(Notifications notification){
        log.info("Processing friend request: {} -> {}", notification.getFromUsername(), notification.getToUsername());

        processDirectNotification(notification, NotificationsType.FRIEND_REQUEST);
    }

    @Async("notificationExecutor")
    public void processFriendAccept(Notifications notification){
        log.info("Processing friend accept: {} -> {}", notification.getFromUsername(), notification.getToUsername());
        processDirectNotification(notification, NotificationsType.FRIEND_ACCEPT);
    }

    @Async("notificationExecutor")
    public void processFriendReject(Notifications notification){
        log.info("Processing friend reject: {} -> {}", notification.getFromUsername(), notification.getToUsername());
        processDirectNotification(notification, NotificationsType.FRIEND_REJECT);
    }

    @Async("notificationExecutor")
    public void processBroadcast(Notifications notification){
        log.info("Processing broadcast: {}", notification.getFromUsername());
        try{
            if (notification.getTimestamp() == null){
                notification.setTimestamp(new Date());
            }

            notification.setType(NotificationsType.ADMIN_BROADCAST);

            //send to all currently connected users
            simpMessagingTemplate.convertAndSend("/topic/broadcasts", notification);
            log.info("Broadcast sent to all connected users");

            List<UserNotifications> allUserNotifications = userNotificationRepository.findAll();
            int savedCount = 0;
            for (UserNotifications userNotification : allUserNotifications) {
                String recipientUsername = userNotification.getProfile().getPlayer().getUsername();
                //create an individual copy for each user
                Notifications userCopy = new Notifications();
                userCopy.setType(notification.getType());
                userCopy.setMessage(notification.getMessage());
                userCopy.setFromUsername(notification.getFromUsername());
                userCopy.setToUsername(recipientUsername);
                userCopy.setTimestamp(notification.getTimestamp());
                userCopy.setUserNotifications(userNotification);
                userCopy.setRead(false);

                notificationsRepository.save(userCopy);
                savedCount++;
            }

            log.info("Broadcast saved for {} users (including offline)",  savedCount);
        } catch (Exception e) {
            log.error("Failed to process broadcast: {}", e.getMessage(), e);
        }
    }

    @Async("notificationExecutor")
    public void processClearNotifications(String username){
        log.info("Clearing notifications for user: {}", username);
        try{
            UserNotifications userNotifications = userNotificationRepository.findByProfile_Player_Username(username);

            if (userNotifications == null){
                log.warn("User not found when clearing notifications: {}", username);
                return;
            }

            userNotifications.clearNotifications();
            userNotificationRepository.save(userNotifications);

            Notifications confirmation = new Notifications();
            confirmation.setType(NotificationsType.SERVER_MESSAGE);
            confirmation.setMessage("All notifications cleared");
            confirmation.setTimestamp(new Date());

            simpMessagingTemplate.convertAndSendToUser(username,"/queue/notifications", confirmation);
            log.info("Cleared notifications for user: {}", username);
        } catch (Exception e) {
            log.error("Failed to process clear notifications for user: {}, {}", username, e.getMessage());
        }
    }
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
