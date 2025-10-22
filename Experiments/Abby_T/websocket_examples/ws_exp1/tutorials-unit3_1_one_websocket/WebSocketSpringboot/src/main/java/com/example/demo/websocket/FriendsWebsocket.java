package com.example.demo.websocket;

import com.example.demo.exp.FriendsNotification;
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
        String message = "User connected " + username;
        broadcast(message);
        logger.info("User connected: " + username);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        sessions.remove(username);
        String message = "User disconnected " + username;
        broadcast(message);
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
            sendMessageToPArticularUser(notification.getFriendUsername(), notification.getMessage());
            logger.info("Notification sent from {} to {}",  notification.getUsername(), notification.getFriendUsername());
        }
        else{
            logger.info("Session for {} is not open or does not exist", notification.getFriendUsername());
        }
    }

    //send a broadcast notification such as patches
    public static String sendBroadcast(String message) {
        broadcast(message);
        return message;
    }

    /**
     * Sends a message to a specific user in the chat (DM).
     *
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
    private static void sendMessageToPArticularUser(String username, String message) {
        try {
            sessions.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the chat.
     *
     * @param message The message to be broadcasted to all users.
     */
    private static void broadcast(String message) {
        sessions.forEach((username, userSession) -> {
            try {
                userSession.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

}
