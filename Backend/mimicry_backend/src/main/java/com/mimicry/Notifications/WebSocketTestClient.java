package com.mimicry.Notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.converter.StringMessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Date;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class WebSocketTestClient {

    public static void main(String[] args) throws Exception {
        // Create WebSocket client with SockJS support
        WebSocketStompClient stompClient = new WebSocketStompClient(
                new SockJsClient(
                        Collections.<Transport>singletonList(new WebSocketTransport(new StandardWebSocketClient()))
                )
        );

        // Use String message converter
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        // Add username header to pass your interceptor
        StompHeaders headers = new StompHeaders();
        headers.add("username", "abby"); // must match your test user

        StompSessionHandler sessionHandler = new MyStompSessionHandler();

        // Connect asynchronously
        CompletableFuture<StompSession> futureSession = stompClient.connectAsync(
                "ws://localhost:8080/ws",
                new WebSocketHttpHeaders(),
                headers,
                sessionHandler
        );

        // Wait for connection
        StompSession session = futureSession.get(5, TimeUnit.SECONDS);
        System.out.println("Connected! Session ID: " + session.getSessionId());

        // Keep connection alive and read user input to send messages interactively
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter message to send (or 'exit' to quit): ");
            String msg = scanner.nextLine();
            if ("exit".equalsIgnoreCase(msg)) {
                break;
            }
            session.send("/app/notifications", msg);
        }

        session.disconnect();
        System.out.println("Session disconnected");
    }

    public static class MyStompSessionHandler implements StompSessionHandler {

        @Override
        public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
            System.out.println("Session established: " + session.getSessionId());
            // Subscribe to personal notification queue
            session.subscribe("/user/abby/queue/notifications", this);
        }

        @Override
        public void handleException(StompSession session, StompCommand command,
                                    StompHeaders headers, byte[] payload, Throwable exception) {
            System.err.println("Exception in STOMP session: " + exception.getMessage());
        }

        @Override
        public void handleTransportError(StompSession session, Throwable exception) {
            System.err.println("Transport error: " + exception.getMessage());
        }

        @Override
        public Type getPayloadType(StompHeaders headers) {
            return Notifications.class; // treat messages as Strings
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            System.out.println("Received: " + payload);
        }
    }
}








