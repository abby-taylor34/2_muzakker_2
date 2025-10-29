package com.cs309.websocket3.chat;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Date;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Represents a WebSocket chat server for handling real-time communication
 * between users. Each user connects to the server using their unique
 * username. Chat history is stored in a Spring-managed repository.
 *
 * The server supports:
 * - Broadcasting messages to all connected users
 * - Direct messaging to specific users (DMs)
 * - Sending chat history to newly connected users
 * - Broadcasting list of online users
 *
 * Example URL: ws://localhost:8080/chat/username
 */
@Controller
@ServerEndpoint(value = "/chat/{username}")
public class ChatSocket {

    // Cannot autowire static directly; this method allows setting the repository
    private static MessageRepository msgRepo;

    @Autowired
    public void setMessageRepository(MessageRepository repo) {
        msgRepo = repo;
    }

    // Store all socket sessions and their corresponding usernames
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

    // Timestamp formatter
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");

    /**
     * Called when a new WebSocket connection is established.
     *
     * @param session  represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     * @throws IOException if an I/O error occurs
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("Entered into Open");

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        // Send chat history to the newly connected user
        sendPrivate(username, getChatHistory());

        // Broadcast that a new user joined
        broadcastSystemMessage("User: " + username + " has Joined the Chat");
        broadcastOnlineUsers();
    }

    /**
     * Handles incoming WebSocket messages from a client.
     *
     * @param session The WebSocket session representing the client's connection.
     * @param message The message received from the client.
     * @throws IOException if an I/O error occurs
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        logger.info("Entered into Message: Got Message: " + message);
        String username = sessionUsernameMap.get(session);

        // Direct message to a user using the format "@username <message>"
        if (message.startsWith("@")) {
            String[] parts = message.split("\\s+", 2);
            if (parts.length < 2) return;

            String destUsername = parts[0].substring(1); // remove '@'
            String msgBody = parts[1];

            sendPrivate(destUsername, "[DM from " + username + "]: " + msgBody);
            sendPrivate(username, "[DM to " + destUsername + "]: " + msgBody);
        } else { // Broadcast to all
            broadcast(formatTime() + " " + username + ": " + message);
        }

        // Save chat history to repository
        msgRepo.save(new Message(username, message));
    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     * @throws IOException if an I/O error occurs
     */
    @OnClose
    public void onClose(Session session) throws IOException {
        logger.info("Entered into Close");

        String username = sessionUsernameMap.get(session);
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        // Broadcast user disconnect
        broadcastSystemMessage(username + " disconnected");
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
        logger.info("Entered into Error");
        String username = sessionUsernameMap.get(session);
        logger.error("Error for user " + username, throwable);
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
            logger.info("Exception sending private message to " + username + ": " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all connected users.
     *
     * @param message The message to broadcast.
     */
    private void broadcast(String message) {
        sessionUsernameMap.keySet().forEach(session -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("Exception broadcasting message: " + e.getMessage());
            }
        });
    }

    /**
     * Broadcasts a system message to all connected users.
     *
     * @param message The system message to broadcast.
     */
    private void broadcastSystemMessage(String message) {
        broadcast(formatTime() + " " + message);
    }

    /**
     * Broadcasts the list of currently online users.
     */
    private void broadcastOnlineUsers() {
        String users = String.join(", ", usernameSessionMap.keySet());
        broadcast(formatTime() + " Online users: " + users);
    }

    /**
     * Returns the chat history from the repository as a formatted string.
     *
     * @return A string representation of all previous messages.
     */
    private String getChatHistory() {
        List<Message> messages = msgRepo.findAll();
        StringBuilder sb = new StringBuilder();
        if (messages != null) {
            for (Message message : messages) {
                sb.append(message.getUserName())
                        .append(": ")
                        .append(message.getContent())
                        .append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Returns the current timestamp formatted for messages.
     *
     * @return A string representing the current time.
     */
    private String formatTime() {
        return "[" + timeFormat.format(new Date()) + "]";
    }

} // end of ChatSocket class
