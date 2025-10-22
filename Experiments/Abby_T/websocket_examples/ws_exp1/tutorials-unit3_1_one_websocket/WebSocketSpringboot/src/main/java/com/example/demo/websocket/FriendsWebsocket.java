package com.example.demo.websocket;

import com.example.demo.exp.Friends;
import com.example.demo.exp.FriendsNotification;
import com.example.demo.exp.FriendsService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Component
@ServerEndpoint("/friends/{username}")
public class FriendsWebsocket {
    private static final Logger logger =  LoggerFactory.getLogger(FriendsWebsocket.class);

    private static Map<String, Session> sessions = new HashMap<>();
    private static FriendsService staticFriendsService;

    @Autowired
    public static void setFriendsService(FriendsService friendsService) {
        staticFriendsService = friendsService;
    }

    private String username;

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        this.username = username;
        sessions.put(username, session);
        logger.info("User connected: " + username);
        broadcast("User connected: " + username);

        sendFriendsList(username);
        sendingPendingRequests(username);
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

    @OnMessage
    public void onMessage(String message, Session session) {
        try{
            Map<String, String> data = parseJson(message);
            String action = data.get("action");
            String from = data.get("from");
            String to = data.get("to");

            if ("BROADCAST".equals(action)) {
                String msg = data.get("message");
                broadcast(msg);
                return;
            }

            if (action == null || from == null || to == null) {
                return;
            }

            switch (action) {
                case "ADD_FRIEND":
                    staticFriendsService.sendFriendRequest(from, to);
                    FriendsNotification friendNotification = new FriendsNotification(to,from, "Friend request recieved from " + from);
                    sendNotification(friendNotification);
                    break;
                case "ACCEPT_FRIEND":
                    staticFriendsService.acceptFriendRequest(from, to);
                    FriendsNotification friendNotification2 = new FriendsNotification(to,from, from + " accepted your friend request.");
                    sendNotification(friendNotification2);
                    break;
                case "REMOVE_FRIEND":
                    staticFriendsService.removeFriend(from, to);
                    FriendsNotification friendNotification3 = new FriendsNotification(to,from, from + " removed you as a friend.");
                    sendNotification(friendNotification3);
                    break;
            }

            sendFriendsList(from);
            sendFriendsList(to);
            sendingPendingRequests(from);
            sendingPendingRequests(to);
        } catch (Exception e){
            logger.error("Error for user {}: {}", username, e.getMessage());
        }
    }
    //sending a notification
    public static void sendNotification(FriendsNotification notification) {
        Session session = sessions.get(notification.getFriendUsername());
        if (session != null && session.isOpen()) {
            String msg = "{\"type\":\"NOTIFICATION\",\"message\":\"" + escapeJson(notification.getMessage()) + "\"}";
            sendMessageToPArticularUser(notification.getFriendUsername(), msg);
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

    private static void sendFriendsList(String username){
        if (staticFriendsService == null) return;

        List<String> friends = new ArrayList<>();
        staticFriendsService.viewFriends(username)
                .forEach(f -> friends.add(f.getFriendUsername()));

        Session session = sessions.get(username);
        if (session != null && session.isOpen()) {
            String json = String.format("{\"type\":\"FRIENDS_LIST\",\"friends\":%s}", toJsonArray(friends));
            sendMessageToPArticularUser(username, json);
        }
    }

    private static void sendingPendingRequests(String username){
        if (staticFriendsService == null) return;

        List<String> pending = new ArrayList<>();
        staticFriendsService.viewRequests(username)
                .forEach(r -> pending.add(r.getUsername())); // requester’s username

        Session session = sessions.get(username);
        if (session != null && session.isOpen()) {
            String json = String.format("{\"type\":\"PENDING_REQUESTS\",\"requests\":%s}", toJsonArray(pending));
            sendMessageToPArticularUser(username, json);
        }
    }

    private static String toJsonArray(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append("\"").append(list.get(i)).append("\"");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // Simple parser for basic JSON key/value pairs
    private static Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim().replaceAll("[{}\"]", "");
        String[] pairs = json.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) map.put(kv[0].trim(), kv[1].trim());
        }
        return map;
    }

    private static String escapeJson(String str) {
        return str.replace("\"", "\\\"");
    }

}
