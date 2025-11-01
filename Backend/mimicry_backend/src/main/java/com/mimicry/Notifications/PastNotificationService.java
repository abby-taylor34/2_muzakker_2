package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PastNotificationService {

    private final NotificationsRepository notificationsRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    public void sendPastNotifications(String username){
        log.info("Sending past notifications for user: {}", username);
        try{
            UserNotifications receiverNotifications = userNotificationRepository.findByProfile_Player_Username(username);

            if(receiverNotifications == null){
                log.error("User notifications not found for user: {}", username);
                return;
            }

            List<Notifications> pastPrivate = notificationsRepository.findUnreadByUsername(username);

            List<Notifications> broadcasts = notificationsRepository.findByToUsernameAndTypeAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);

            int totalUnread = pastPrivate.size() + broadcasts.size();

            if (totalUnread == 0){
                log.info("No past notifications for user: {}", username);
                return;
            }

            Notifications unreadCount = new Notifications();
            unreadCount.setType(NotificationsType.SERVER_MESSAGE);
            unreadCount.setMessage(totalUnread + " unread notification(s)");
            unreadCount.setTimestamp(new Date());

            simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", unreadCount);

            //send private notifications first
            for (Notifications notifications : pastPrivate) {
                try{
                    simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", notifications);
                    notifications.setRead(true);
                    notificationsRepository.save(notifications);
                } catch (Exception e){
                    log.error("Failed to send past notifications for user {}", username, e);
                }
            }

            //send broadcasts second
            for (Notifications notifications : broadcasts) {
                try {
                    simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", notifications);
                    notifications.setRead(true);
                    notificationsRepository.save(notifications);
                } catch (Exception e) {
                    log.error("Failed to send past broadcasts for user {}", username, e);
                }
            }

            log.info("Sent {} past notifications to {}", totalUnread, username);
        } catch (Exception e) {
            log.error("Failed to send past notifications for user {}", username, e);
        }
    }
}
