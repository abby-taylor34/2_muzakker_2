package com.mimicry.Notifications;

import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandler;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.Collections;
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

        // Add username header to pass your interceptor
        StompHeaders headers = new StompHeaders();
        headers.add("username", "abby");  // must match your test user

        StompSessionHandler sessionHandler = new MyStompSessionHandler();

        // Connect asynchronously
        CompletableFuture<StompSession> futureSession = stompClient.connectAsync(
                "ws://localhost:8080/ws",
                new WebSocketHttpHeaders(),
                headers,
                sessionHandler
        );

        // Wait for connection to complete
        StompSession session = futureSession.get(5, TimeUnit.SECONDS);

        System.out.println("Connected! Session ID: " + session.getSessionId());

        session.send("/app/notifications", "Hello from test client");

        // Keep the client alive to receive messages
        Thread.sleep(5000);
        System.out.println("Sent message");
        session.disconnect();
    }

    public static class MyStompSessionHandler implements StompSessionHandler {

        @Override
        public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
            System.out.println("Connected! Session ID: " + session.getSessionId());
            // Example subscription for testing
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
            // Return byte[] if you want raw messages, or a class if using Jackson
            return String.class;
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            System.out.println("Received: " + payload);
        }
    }
}








