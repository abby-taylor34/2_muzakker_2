package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version finished)
 *
 * PastNotificationService makes sure to properly process and send all past notifications needed for the user.
 * This takes in when the user or if the user is online and gets calls brought to it via NotificationsService.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PastNotificationService {
    /*
    Make the repositories and the messaging template for the functioning of the service.
     */
    private final NotificationsRepository notificationsRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    /*
    sendPastNotifications is the function we use to find all the unsent past notifications and send them to the user.
     */
    public void sendPastNotifications(String username){
        //log that the past notifications are coming
        log.info("Sending past notifications for user: {}", username);
        //try to send the past notifications
        try{
            //find the UserNotifications for the user inputted to the function
            UserNotifications receiverNotifications = userNotificationRepository.findByProfile_Player_Username(username);
            //if there is no UserNotifications for the user
            if(receiverNotifications == null){
                //log the error
                log.error("User notifications not found for user: {}", username);
                return;
            }

            /*
            Find the private notifications and the broadcasts for the users.
            For the pastPrivate, we use the findByToUsernameAndTypeNotAndReadFalse for the username and the type not is ADMIN_BROADCAST.
            For the broadcasts, we user the findByToUsernameAndTypeAndReadFalse for the username and the type ADMIN_BROADCAST.
             */
            List<Notifications> pastPrivate = notificationsRepository.findByToUsernameAndTypeNotAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);
            List<Notifications> broadcasts = notificationsRepository.findByToUsernameAndTypeAndReadFalse(username, NotificationsType.ADMIN_BROADCAST);
            //find the total unread from the private size and the broadcast size
            int totalUnread = pastPrivate.size() + broadcasts.size();

            //if the total unread is zero, the user has no past notifications
            if (totalUnread == 0){
                //log that there is no past notifications
                log.info("No past notifications for user: {}", username);
                //create a welcome message Notifications object using the SERVER_MESSAGE
                Notifications welcome = new Notifications();
                welcome.setType(NotificationsType.SERVER_MESSAGE);
                welcome.setMessage("Welcome back. No new notifications.");
                welcome.setTimestamp(new Date());
                //send the welcome message Notifications object to the user and return
                simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", welcome);
                return;
            }

            //create a unread notification count for the user's welcome message if they have notifications
            Notifications unreadCount = new Notifications();
            unreadCount.setType(NotificationsType.SERVER_MESSAGE);
            unreadCount.setMessage(totalUnread + " unread notification(s)");
            unreadCount.setTimestamp(new Date());
            //send the welcome message to the user
            simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", unreadCount);

            //make a list for all the notifications to send and add all private and broadcast Notifications objects to it
            List<Notifications> allToSend = new ArrayList<>();
            allToSend.addAll(pastPrivate);
            allToSend.addAll(broadcasts);

            //create a sentCount variable for tracking the amount of notifications
            int sentCount = 0;
            //for each Notifications object in allToSend
            for (Notifications notification : allToSend) {
                //try to send the notifications to the user via the messaging template
                try{
                    simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", notification);
                    //set the notifications as read
                    notification.setRead(true);
                    //increment the sentCount
                    sentCount++;
                } catch (Exception e){
                    //if the send fails, log the error
                    log.error("Failed to send notification {} to user {}", notification.getId(), username);
                }
            }
            //save all the notifications to the repository
            notificationsRepository.saveAll(allToSend);
            //log that the notifications have been sent
            log.info("Sent {}/{} past notifications to {}", sentCount, totalUnread, username);
        } catch (Exception e) {
            //if the sending fails, log the error
            log.error("Failed to send past notifications for user {}", username, e);
        }
    }
}
