//package com.example.demo.websocket;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.websocket.*;
//import jakarta.websocket.server.PathParam;
//import jakarta.websocket.server.ServerEndpoint;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@ServerEndpoint("/notifications/{username}")
//public class NotificationsWebsocket {
//
//    private static final Logger logger = LoggerFactory.getLogger(NotificationsWebsocket.class);
//    private static final ObjectMapper mapper = new ObjectMapper();
//    private static Map<String, Session> sessions = new HashMap<>();
//
//    private NotificationsRepository getRepo() {
//        return SpringContext.getBean(NotificationsRepository.class);
//    }
//
//    @OnOpen
//    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
//        if (username == null || username.isEmpty()) {
//            logger.warn("Username is null or empty");
//            session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "Username required"));
//            return;
//        }
//
//        sessions.put(username, session);
//        logger.info("WebSocket connected: {}", username);
//
//        sendPendingNotifications(username);
//    }
//
//    @OnClose
//    public void onClose(@PathParam("username") String username){
//        sessions.remove(username);
//        logger.info("WebSocket disconnected: {}", username);
//    }
//
//    @OnError
//    public void onError(Session session, Throwable error){
//        logger.error("WebSocket error: ", error);
//    }
//
//    @OnMessage
//    public void onMessage(String message, @PathParam("username") String username){
//        logger.info("Received message from {}: {}", username, message);
//    }
//
//    public static void sendNotification(String fromUsername, String toUsername, String message){
//        Session session = sessions.get(toUsername); // send to recipient
//        Notifications notification = new Notifications(message, fromUsername, toUsername, LocalDateTime.now(), );
//
//        if (session != null && session.isOpen()) {
//            try {
//                String json = mapper.writeValueAsString(notification);
//                session.getBasicRemote().sendText(json);
//                logger.info("Notification sent from {} to {}", fromUsername, toUsername);
//            } catch (IOException e) {
//                logger.error("Failed to send notification to {}", toUsername, e);
//            }
//        } else {
//            logger.info("Session for {} is null or closed, notification will be stored", toUsername);
//            // Optionally store notification in DB
//            SpringContext.getBean(NotificationsRepository.class).save(notification);
//        }
//    }
//
//    private void sendPendingNotifications(String username){
//        List<Notifications> stored = getRepo().findByToUsername(username);
//        Session session = sessions.get(username);
//
//        if (session != null && session.isOpen()) {
//            for (Notifications notification : stored) {
//                try {
//                    String json = mapper.writeValueAsString(notification);
//                    session.getBasicRemote().sendText(json);
//                    notification.setSent(true); // mark as sent
//                    getRepo().save(notification);
//                } catch (IOException e) {
//                    logger.error("Error sending stored notifications to {}", username, e);
//                }
//            }
//            logger.info("Sent {} pending notifications to {}", stored.size(), username);
//        }
//    }
//}

