package com.example.demo.websocket;

import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class WebSocketTestClient {

    public static void main(String[] args) throws Exception {
        final String username = "user1";  // Fixed test username you assign and server accepts

        Transport webSocketTransport = new WebSocketTransport(new StandardWebSocketClient());
        SockJsClient sockJsClient = new SockJsClient(Collections.singletonList(webSocketTransport));

        WebSocketStompClient stompClient = new WebSocketStompClient(sockJsClient);
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        String url = "ws://localhost:8080/notifications?username=" + username;

        CompletableFuture<StompSession> futureSession = stompClient.connectAsync(
                url,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        System.out.println("Connected to server as user: " + username);
                    }

                    @Override
                    public void handleTransportError(StompSession session, Throwable exception) {
                        System.err.println("Transport error: " + exception.getMessage());
                    }
                });

        StompSession session = futureSession.get(5, TimeUnit.SECONDS);

        System.out.println("Subscribed as user: " + username);

        BlockingQueue<String> blockingQueue = new ArrayBlockingQueue<>(1);

        session.subscribe("/user/queue/notifications", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Notifications.class;  // Use your message class if applicable
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                Notifications notification = (Notifications) payload;
                System.out.println("Received notification from " + notification.getFromUsername()
                        + " to " + notification.getToUsername() + ": " + notification.getMessage()
                        + " at " + notification.getTimestamp());
                blockingQueue.offer(payload.toString());
            }
        });

        // Compose a test message. Replace with your Notification class if needed
        Notifications testNotification = new Notifications(
                "Hello from user1",       // message
                "user1",                  // fromUsername
                "user1",                  // toUsername (send to self for test)
                new Date(),      // timestamp
                NotificationType.FRIEND_REQUEST // type (or your desired type)
        );


        session.send("/app/sendNotification", testNotification);

        // Wait for message receipt or timeout
        String received = blockingQueue.poll(10, TimeUnit.SECONDS);
        if (received != null) {
            System.out.println("Test passed, message received: " + received);
        } else {
            System.out.println("Test failed, no message received within timeout.");
        }

        session.disconnect();
        System.exit(0);
    }
}




