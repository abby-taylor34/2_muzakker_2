package com.mimicry.Notifications;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * WebSocketConfig creates the endpoint instance for the WebSocket server.
 *
 * The link can be seen as follows:
 * ws://localhost:8080/notifications
 *
 * For our server, it can be seen as follows:
 * ws://coms-3090-035.class.las.iastate.edu:8080/notifications
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig {
    /*
    Make a new server endpoint using the Bean
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}

