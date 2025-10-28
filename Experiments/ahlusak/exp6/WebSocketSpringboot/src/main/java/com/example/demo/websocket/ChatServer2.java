package com.example.demo.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Represents a WebSocket chat server for handling real-time communication
 * between users in Room #2. Each user connects to the server using their unique
 * username.
 *
 * This class is annotated with Spring's `@ServerEndpoint` and `@Component`
 * annotations, making it a WebSocket endpoint that can handle WebSocket
 * connections at the "/chat/2/{username}" endpoint.
 *
 * Example URL: ws://localhost:8080/chat/2/username
 *
 * The server provides functionality for broadcasting messages to all connected
 * users and sending messages to specific users (DMs). It also keeps track
 * of online users and system messages for joins/leaves.
 */
@ServerEndpoint("/chat/2/{username}")
@Component
public class ChatServer2 {

    // Store all socket sessions and their corresponding usernames
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    // server-side logger
    private final Logger logger = LoggerFactory.getLogger(ChatServer2.class);

    // timestamp formatter for messages
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");

    /**
     * Called when a new WebSocket connection is established.
     *
     * @param session  represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("[Room #2][onOpen] " + username);

        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists.");
            session.close();
            return;
        }

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        sendPrivate(username, "Welcome to chat room #2, " + username);
        broadcastSystemMessage(username + " joined room #2");
        broadcastOnlineUsers();
    }

    /**
     * Handles incoming WebSocket messages from a client.
     *
     * @param session The WebSocket session representing the client's connection.
     * @param message The message received from the client.
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[Room #2][onMessage] " + username + ": " + message);

        if (message.startsWith("@")) {
            String[] parts = message.split("\\s+", 2);
            if (parts.length < 2) return;

            String dest = parts[0].substring(1); // remove '@'
            String msgBody = parts[1];
            sendPrivate(dest, "[DM from " + username + "]: " + msgBody);
            sendPrivate(username, "[DM to " + dest + "]: " + msgBody);
        } else {
            broadcast(formatTime() + " " + username + ": " + message);
        }
    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
        logger.info("[Room #2][onClose] " + username);

        broadcastSystemMessage(username + " left room #2");
        broadcastOnlineUsers();
    }

    /**
     * Handles WebSocket errors that occur during the connection.
     *
     * @param session   The WebSocket session where the error occurred.
     * @param throwable The Throwable representing the error condition.
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[Room #2][onError] " + username + ": " + throwable.getMessage());
    }

    /**
     * Sends a private message to a specific user.
     *
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
    private void sendPrivate(String username, String message) {
        try {
            Session s = usernameSessionMap.get(username);
            if (s != null) s.getBasicRemote().sendText(formatTime() + " " + message);
        } catch (IOException e) {
            logger.error("[Room #2][DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the chat.
     *
     * @param message The message to be broadcasted.
     */
    private void broadcast(String message) {
        sessionUsernameMap.keySet().forEach(session -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.error("[Room #2][Broadcast Exception] " + e.getMessage());
            }
        });
    }

    /**
     * Broadcasts a system message to all users.
     *
     * @param msg The system message content.
     */
    private void broadcastSystemMessage(String msg) {
        broadcast(formatTime() + " " + msg);
    }

    /**
     * Broadcasts the list of currently online users in Room #2.
     */
    private void broadcastOnlineUsers() {
        String users = String.join(", ", usernameSessionMap.keySet());
        broadcast(formatTime() + " Online users (Room #2): " + users);
    }

    /**
     * Returns the current time formatted for messages.
     *
     * @return The formatted timestamp string.
     */
    private String formatTime() {
        return "[" + timeFormat.format(new Date()) + "]";
    }
}
