package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final PastNotificationService pastNotificationService;

    @EventListener
    public void handleWebSocketConnect(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
        String username = sessionAttrs != null ? (String) sessionAttrs.get("username") : null;
        String sessionId = accessor.getSessionId();

        if (username != null){
            log.info("User connected: {} (session: {})", username, sessionId);

            try{
                pastNotificationService.sendPastNotifications(username);
            } catch(Exception e){
                log.error("Failed to send past notifications to {}: {}", username, e.getMessage(), e);
            }
        } else{
            log.warn("User connected without username (session = {})", sessionId);
        }
    }

    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
        String username = sessionAttrs != null ? (String) sessionAttrs.get("username") : null;
        String sessionId = accessor.getSessionId();

        if (username != null) {
            log.info("User disconnected: {} (session: {})", username, sessionId);
        }
        else{
            log.info("A user disconnected but the username is unknown. (session = {})", sessionId);
        }
    }
}
