package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final PastNotificationService pastNotificationService;
    private final Set<String> processedUsers = ConcurrentHashMap.newKeySet(); //tracks processed users

    @EventListener
    public void handleWebSocketConnect(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        log.info("Session connected: {}", sessionId);
    }

    @EventListener
    public void handleWebSocketSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) accessor.getSessionAttributes().get("username");
        String sessionId = accessor.getSessionId();

        if (username != null && !processedUsers.contains(sessionId)) {
            log.info("User subscribed: {} (session: {})", username, sessionId);
            if (!processedUsers.contains(sessionId)) {
                processedUsers.add(sessionId);
                log.info("Sending past notifications to {}", username);

                try{
                    pastNotificationService.sendPastNotifications(username);
                } catch (Exception e) {
                    log.warn("Failed to send past notifications to {}", username, e);
                }
            }
        }
    }

    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) accessor.getSessionAttributes().get("username");
        String sessionId = accessor.getSessionId();

        if (username != null){
            log.info("User disconnected: {} (session: {})", username, sessionId);
            processedUsers.remove(sessionId);
        } else {
            log.warn("A user disconnected but the username is unknown (session: {})", sessionId);
        }
    }
}
