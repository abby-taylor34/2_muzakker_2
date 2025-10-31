package com.mimicry.Notifications;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025
 *
 * WebSocketConfig creates the general server endpoint for the NotificationServer
 * This can be seen as http://localhost:8080/notifications/{username}
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig {
    //make a new server endpoint
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}

