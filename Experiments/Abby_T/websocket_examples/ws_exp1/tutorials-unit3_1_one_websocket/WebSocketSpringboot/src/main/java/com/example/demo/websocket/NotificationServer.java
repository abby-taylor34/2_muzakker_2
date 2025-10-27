package com.example.demo.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

/**
 * @Author: Abby Taylor
 * @Date: 10/26/2025
 *
 * In NotificationServer you will find the general groundwork for a simple version of Notifications implement.
 *
 * Currently there is no security or authentification service since it was getting a tad complex. I think this is
 * something we will need to attempt to implement in the future.
 *
 * To run this application, please "mvn clean install"-ation in the terminal and then run the NotificationsApplication.java
 * file. You should see that the server is running in the logs. Then, the index.html file is STATIC, meaning you CAN
 * access it in the browser right now. Use http://localhost:8080/index.html to access!
 *
 * In index.html, you will enter a username and then if it connects properly, a dropdown will come with a recipient username
 * and a message box. You can also select the type of notification (we will implement types for the buttons a user presses) and
 * then it will send the message how you want it. Messages for any friend type notification DO NOT require a message, but do require
 * a user to send them too. Admin broadcasts DO require a message but don't require a user to send it too.
 */
@ServerEndpoint("/notifications/{username}")
@Component
public class NotificationServer {
    /**
     * These Hashtable's map the username to a session and vice versa. This is so we know they exist
     * in the server. I think this can become a authentification service eventually(?)
     */
    private static Map<String, Session> usernameSessionMap= new Hashtable<>();
    private static Map<Session, String> sessionUsernameMap= new Hashtable<>();

    /**
     * Logger is the way our console continues to output certain logs such as if a user connected,
     * notifications being sent, messages, etc.
     */
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /**
     * The direct connect to a dummy database I made.
     */
    private static NotificationsRepository notificationsRepository;
    @Autowired
    public void setNotificationsRepository(NotificationsRepository repo) {
        NotificationServer.notificationsRepository = repo;
    }

    /**
     * This method is called when a new WebSocket connection is established.
     *
     * TAKEN FROM THE CHATSERVER TUTORIAL
     *
     * @param session represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {

        // server side log
        log.info("[onOpen] " + username);

        // Handle the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }
        else {
            // map current session with username
            sessionUsernameMap.put(session, username);

            // map current username with session
            usernameSessionMap.put(username, session);

            //edit: edited it to be a notification server
            sendMessageToPArticularUser(username, "Welcome to the notification server, " + username);
            sendMessageToPArticularUser(username, "Let's see if you have any messages from while you were gone!");

            /*
             * Here is where the past notifications would be sent
             */
            pastNotifications(username);
        }
    }

    /**
     * This method is called when a user leaves the WebSocket connection.
     *
     * TAKEN FROM THE CHATSERVER TUTORIAL
     *
     * @param session
     * @throws IOException
     */
    @OnClose
    public void onClose(Session session) throws IOException {
        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        log.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    /**
     * This method is called when someone sends a notification.
     *
     * DEVELOPED FROM THE CHATSERVER TUTORIAL
     *
     * @param session
     * @param message
     * @throws IOException
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        //find the username of the person accessing
        String username = sessionUsernameMap.get(session);
        //log that the user is attempting to send a message
        log.info("[onMessage] " + username + ": " + message);

        //if the user is not logged into the session
        if (!usernameSessionMap.containsKey(username)) {
            ObjectMapper objectMapper = new ObjectMapper();
            Notifications notification = objectMapper.readValue(message, Notifications.class);
            Date currentDate = new Date();
            notification.setTimestamp(currentDate);
            notification.setRead(false);
            notificationsRepository.save(notification);
        }

        //try to do the following
        try{
            //create a new ObjectMapper for parsing
            ObjectMapper mapper = new ObjectMapper();
            //create a new Notifications object based on the read message
            Notifications notification = mapper.readValue(message, Notifications.class);

            //set the current time and date into the Notifications object
            Date currentDate = new Date();
            notification.setTimestamp(currentDate);
            notification.setRead(true);

            //if the repository is not null
            if (notificationsRepository != null) {
                //save the notification to the database and log it
                notificationsRepository.save(notification);
                log.info("Notification saved to database");
            } else {
                //if the repository is null, warn the console of such
                log.warn("Repository is null, cannot save to database");
            }

            /**
             * if the notification is labeled as a BROADCAST
             *
             * MY THOUGHTS: this is also where we would implement a check to make sure the User is labeled
             * as an admin as well.
             */
            if (notification.getType() == NotificationType.ADMIN_BROADCAST){
                //broadcast the message to all users
                broadcast(mapper.writeValueAsString(notification));
            }
            /**
             * if the notification is anything else
             *
             * MY THOUGHTS: for this part, this is where we would develop a outside function to derive the type and call
             * it within sendMessageToPArticularUser so we can make a generic message besides for the admin broadcast.
             */
            else{
                //send a private notification to the applicable user
                sendMessageToPArticularUser(notification.getToUsername(), mapper.writeValueAsString(notification));
            }
        } catch (Exception e){ //catch the error if one is thrown
            log.error(e.getMessage());
        }

    }

    /**
     * This method is called upon an error with the websocket
     *
     * @param session
     * @param error
     * @throws IOException
     */
    @OnError
    public void onError(Session session, Throwable error) throws IOException {
        //find the username associated with the error and log the error
        String username = sessionUsernameMap.get(session);
        log.info("[onError] " + username + ": " + error.getMessage());
    }

    /**
     * Sends a notification to a specific user.
     *
     * MY THOUGHTS: this function would call a stringBuilder function that builds a generic message
     * for the types of notifications we offer.
     *
     * TAKEN FROM CHATSERVER TUTORIAL.
     *
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
    private void sendMessageToPArticularUser(String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.info("[Notification Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the server.
     *
     * TAKEN FROM CHATSERVER TUTORIAL
     *
     * @param message The message to be broadcasted to all users.
     */
    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }

    /**
     * Implementation for storing and giving out past notifications for logged out Users
     *
     * The idea would be that any messages sent to the user when not in the session will be stored in a list
     * or an array which would be sent to them onOpen
     */
    private void pastNotifications(String username){
        List<Notifications> pastNotif = new ArrayList<>();
        pastNotif = notificationsRepository.findAll();
        List<Notifications> unreadNotifs = new ArrayList<>();

        for (Notifications notifications : pastNotif) {
            if (notifications.getType() == NotificationType.ADMIN_BROADCAST && !notifications.isRead()){
                unreadNotifs.add(notifications);
            }
            if (notifications.getToUsername().equals(username) && !notifications.isRead()) {
                unreadNotifs.add(notifications);
            }
        }
        sendMessageToPArticularUser(username, " " + unreadNotifs.size() + " notifications unread: ");
        for (Notifications notifications : unreadNotifs) {
            notifications.setRead(true);
            sendMessageToPArticularUser(notifications.getToUsername(), notifications.getMessage());
        }
    }
}
