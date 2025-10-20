package com.example.demo.exp;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@ServerEndpoint("/friends/{username}")
public class FriendsWebsocket {
    private static final Logger logger =  LoggerFactory.getLogger(FriendsWebsocket.class);

    private static Map<String, Session> sessions = new HashMap<>();

    private String username;

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        this.username = username;
        sessions.put(username, session);
        logger.info("User connected: " + username);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        sessions.remove(username);
        logger.info("User disconnected: " + username);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("Error for user {}: {}", username, throwable.getMessage());
    }

    //sending a notification
    public static void sendNotification(FriendsNotification notification) {
        Session session = sessions.get(notification.getFriendUsername());
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(
                        notification.getUsername() + ": " + notification.getMessage()
                );
                logger.info("Notification sent to {}", notification.getFriendUsername());
            } catch (IOException e) {
                logger.error("Failed to send notification to {}: {}", notification.getFriendUsername(), e.getMessage());
            }
        }
    }
}
