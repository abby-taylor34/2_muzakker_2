package com.mimicry.Lobbies;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket configuration class for the Mimicry application.
 *
 * This configuration enables WebSocket message handling, using STOMP protocol
 * for messaging. It defines the endpoint for WebSocket connections and configures
 * the message broker for routing messages between clients and the server.
 *
 * Key responsibilities:
 *     Registering STOMP endpoints that clients can connect to
 *     Configuring message broker for application destination prefixes
 *     Setting up user destination prefix for private messaging
 *
 * Author: Anna Hlusak
 */
@Configuration
@EnableWebSocketMessageBroker
@EnableScheduling
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Registers STOMP endpoints that clients will use to connect to the WebSocket server.
     *
     * This method configures a SockJS fallback option to support browsers that
     * do not support native WebSocket connections.
     *
     * @param registry the {@link StompEndpointRegistry} used to register endpoints
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    /**
     * Configures the message broker for routing messages from server to clients.
     *
     * This method sets application destination prefixes for messages that
     * should be routed to @MessageMapping methods, enables an in-memory simple broker
     * for broadcasting messages to topics, and defines the user destination prefix
     * for sending messages to specific users.
     *
     * @param registry the {@link MessageBrokerRegistry} used to configure the broker
     **/
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/topic", "/queue", "/user");
        registry.setUserDestinationPrefix("/user");
    }
}