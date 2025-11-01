package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationsService {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final NotificationsRepository notificationsRepository;
    private final UserNotificationRepository userNotificationRepository;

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

            simpMessagingTemplate.convertAndSend("/topic/broadcasts", notification);
            log.info("Broadcast sent to all connected users");

            List<UserNotifications> allUserNotifications = userNotificationRepository.findAll();
            for (UserNotifications userNotification : allUserNotifications) {
                String recipientUsername = userNotification.getProfile().getPlayer().getUsername();
                Notifications userCopy = new Notifications();
                userCopy.setType(notification.getType());
                userCopy.setMessage(notification.getMessage());
                userCopy.setFromUsername(notification.getFromUsername());
                userCopy.setToUsername(recipientUsername);
                userCopy.setTimestamp(notification.getTimestamp());
                userCopy.setUserNotifications(userNotification);
                userCopy.setRead(false);

                notificationsRepository.save(userCopy);
            }

            log.info("Broadcast saved for offline users");
        } catch (Exception e) {
            log.error("Failed to process broadcast: {}", e.getMessage());
        }
    }

    @Async("notificationExecutor")
    public void processClearNotifications(String username){
        log.info("Clearing notifications for user: {}", username);
        try{
            UserNotifications userNotifications = userNotificationRepository.findByProfile_Player_Username(username);
            if (userNotifications != null){
                userNotifications.clearNotifications();
                userNotificationRepository.save(userNotifications);

                Notifications confirmation = new Notifications();
                confirmation.setType(NotificationsType.SERVER_MESSAGE);
                confirmation.setMessage("All notifications cleared.");
                confirmation.setTimestamp(new Date());

                simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", confirmation);
                log.info("Cleared notifications for user: {}", username);
            }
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

            UserNotifications recipientNotifications = userNotificationRepository.findByProfile_Player_Username(notification.getToUsername());
            if (recipientNotifications == null){
                log.error("Recipient not found: {}", notification.getToUsername());
                return;
            }

            notification.setUserNotifications(recipientNotifications);

            //try to send via STOMP
            try{
                simpMessagingTemplate.convertAndSendToUser(notification.getToUsername(), "/queue/notifications", notification);
                notification.setRead(true);
                log.info("Notification sent to: {}", notification.getToUsername());
            } catch (Exception e) {
                notification.setRead(false);
                log.error("User offline, saving notification for: {}", notification.getToUsername());
            }

            notificationsRepository.save(notification);
        } catch (Exception e){
            log.error("Failed to process notification: {}", e.getMessage());
        }
    }
}
