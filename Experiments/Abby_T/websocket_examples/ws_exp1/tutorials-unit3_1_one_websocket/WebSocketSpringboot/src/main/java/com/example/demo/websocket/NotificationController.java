// NotificationController.java
package com.example.demo.websocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Controller
public class NotificationController {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private NotificationsRepository notificationsRepository;

    @MessageMapping("/sendNotification")
    public Notifications handleNotification(Notifications message) {
        Logger logger = LoggerFactory.getLogger(this.getClass());

        logger.info("Received notification: type={}, from-{}, to={}, message={}", message.getType(), message.getFromUsername(), message.getToUsername(), message.getToUsername(),message.getMessage());

        message.setTimestamp(new Date());
        notificationsRepository.save(message);

        if (message.getType() == NotificationType.ADMIN_BROADCAST) {
            logger.info("Broadcasting to topic/notifications");
            // Broadcast to all subscribed clients
            simpMessagingTemplate.convertAndSend("/topic/notifications", message);
        } else {
            logger.info("Sending private message to user {}", message.getToUsername());
            // Send private notification to toUsername
            simpMessagingTemplate.convertAndSendToUser(
                    message.getToUsername(),
                    "/queue/notifications",
                    message
            );
        }
        return message;
    }

    @MessageMapping("/someEndpoint")
    public void handleMessage(Notifications message, Principal principal){
        System.out.println("Connected user: " + principal.getName());
    }
//    @MessageMapping("/sendMessage") // Endpoint matching the JavaScript destination
//    @SendTo("/topic/notifications") // Broadcast to subscribers of this topic
//    public Notifications sendMessage(Notifications notification) {
//
//        System.out.println("Received message: " + notification.getMessage()); // Debugging log
//        return notification; // Broadcast the message
//    }
//
//    @MessageMapping("/sendBroadcast")
//    @SendTo("/topic/notifications")
//    public Notifications broadcast(Notifications notification) {
//        if ("ADMIN".equalsIgnoreCase(notification.getFromUsername())) {
//            return notification;
//        }
//        return null;
//    }
//
//    //handle the admin or broadcast notifications
//    @MessageMapping("/sendNotification")
//    public Notifications handleNotification(Notifications notifications) {
//        notifications.setTimestamp(LocalDateTime.now());
//        notificationsRepository.save(notifications);
//        return notifications;
//    }
//
//    //handle the private user-to-user notifications
//    @MessageMapping("/sendToUser")
//    public void handlePrivateNotification(Notifications notifications) {
//        notifications.setTimestamp(LocalDateTime.now());
//        notificationsRepository.save(notifications);
//        simpMessagingTemplate.convertAndSendToUser(notifications.getToUsername(), "/queue/notifications", notifications);
//    }
//
//    @GetMapping("/notifications")
//    public List<Notifications> getAllNotifications() {
//        return notificationsRepository.findAll();
//    }
}
