package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

            List<Notifications> pastPrivate = notificationsRepository.findByToUsernameAndTypeNotAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);

            List<Notifications> broadcasts = notificationsRepository.findByToUsernameAndTypeAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);

            int totalUnread = pastPrivate.size() + broadcasts.size();

            if (totalUnread == 0){
                log.info("No past notifications for user: {}", username);
                Notifications welcome = new Notifications();
                welcome.setType(NotificationsType.SERVER_MESSAGE);
                welcome.setMessage("Welcome back. No new notifications.");
                welcome.setTimestamp(new Date());
                simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", welcome);
                return;
            }

            Notifications unreadCount = new Notifications();
            unreadCount.setType(NotificationsType.SERVER_MESSAGE);
            unreadCount.setMessage(totalUnread + " unread notification(s)");
            unreadCount.setTimestamp(new Date());

            simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", unreadCount);

            List<Notifications> allToSend = new ArrayList<>();
            allToSend.addAll(pastPrivate);
            allToSend.addAll(broadcasts);

            int sentCount = 0;
            for (Notifications notification : allToSend) {
                try{
                    simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", notification);
                    notification.setRead(true);
                    sentCount++;
                } catch (Exception e){
                    log.error("Failed to send notification {} to user {}", notification.getId(), username);
                }
            }

            notificationsRepository.saveAll(allToSend);

            log.info("Sent {}/{} past notifications to {}", sentCount, totalUnread, username);
        } catch (Exception e) {
            log.error("Failed to send past notifications for user {}", username, e);
        }
    }
}
