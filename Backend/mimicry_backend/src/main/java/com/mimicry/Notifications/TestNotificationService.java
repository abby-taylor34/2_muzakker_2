package com.mimicry.Notifications;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class TestNotificationService {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public TestNotificationService(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    public void sendTestNotification(String username, String message) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("from", "server");
            map.put("message", message);
            map.put("timestamp", new Date().toString());

            log.info("Sending {} to {}", username, message);
            simpMessagingTemplate.convertAndSendToUser(username, "/queue/notifications", map);
        } catch (Exception e) {
            log.error("Failed to send to user {}: {}", username, e.getMessage());
        }
    }
}
