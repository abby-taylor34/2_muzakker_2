package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025
 *
 * WebSocketEventListener creates function for handling connections, subscriptions, and disconnects in order
 * to make sure everything is done correctly and without errors so we don't crash the server.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {
    /*
    Create the necessary fields for keeping track and finishing fields.
     */
    private final PastNotificationService pastNotificationService;
    private final Set<String> processedUsers = ConcurrentHashMap.newKeySet();

    /*
    On connect, handleWebSocketConnect makes sur that the session id is fetched and logged.
     */
    @EventListener
    public void handleWebSocketConnect(SessionConnectedEvent event) {
        //get the STOMP header
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        //get the sessionId via the header and log it
        String sessionId = accessor.getSessionId();
        log.info("Session connected: {}", sessionId);
    }

    /*
    On a subscription, handleWebSocketSubscribe makes sure that the user connects and subscribes to all necessary
    links for the Notifications server and service.
     */
    @EventListener
    public void handleWebSocketSubscribe(SessionSubscribeEvent event) {
        //get the STOMP header
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        //get the username from the header
        String username = (String) accessor.getSessionAttributes().get("username");
        //get the session id from the header
        String sessionId = accessor.getSessionId();

        //if the username exists and if processedUsers doesn't contain the sessionId
        if (username != null && !processedUsers.contains(sessionId)) {
            //log that the user is subscribed and processed
            log.info("User subscribed: {} (session: {})", username, sessionId);
            //if doesn't contain the session id
            if (!processedUsers.contains(sessionId)) {
                //add the user to the processed list
                processedUsers.add(sessionId);
                //log that it is sending past notifications to the user
                log.info("Sending past notifications to {}", username);
                //try to send PastNotifications via the service
                try{
                    pastNotificationService.sendPastNotifications(username);
                } catch (Exception e) { //if it fails
                    //log the failure
                    log.warn("Failed to send past notifications to {}", username, e);
                }
            }
        }
    }

    /*
    On the disconnect of a user, handleWebSocketDisconnect makes sure the user properly disconnects and get's the proper
    messaging for so.
     */
    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        //find the accessor header for the event
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        //find the username from the session header
        String username = (String) accessor.getSessionAttributes().get("username");
        //find the sessionId from the header
        String sessionId = accessor.getSessionId();

        //if the username exists, log that the user disconnected and remove them from the processed list
        if (username != null){
            log.info("User disconnected: {} (session: {})", username, sessionId);
            processedUsers.remove(sessionId);
        } else { //if the user doesn't exist, log that they don't to the server.
            log.warn("A user disconnected but the username is unknown (session: {})", sessionId);
        }
    }
}
