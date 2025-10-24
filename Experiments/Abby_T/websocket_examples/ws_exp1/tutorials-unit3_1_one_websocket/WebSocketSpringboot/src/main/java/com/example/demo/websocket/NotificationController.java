// NotificationController.java
package com.example.demo.websocket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class NotificationController {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private NotificationsRepository notificationsRepository;

    @MessageMapping("/sendNotification")
    public Notifications handleNotification(Notifications message) {
        message.setTimestamp(LocalDateTime.now());
        notificationsRepository.save(message);
        if (message.getType() == NotificationType.ADMIN_BROADCAST) {
            // Broadcast to all subscribed clients
            simpMessagingTemplate.convertAndSend("/topic/notifications", message);
        } else {
            // Send private notification to toUsername
            simpMessagingTemplate.convertAndSendToUser(
                    message.getToUsername(),
                    "/queue/notifications",
                    message
            );
        }
        return message;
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
