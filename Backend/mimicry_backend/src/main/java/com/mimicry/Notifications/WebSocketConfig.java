package com.mimicry.Notifications;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025
 *
 * WebSocketConfig creates the general server endpoint for the NotificationServer
 * This can be seen as http://localhost:8080/notifications/{username}
 *
 * As of 11/03/2025, we have the WebSocketMessageBrokerConfigurer implemented to help message mapping and
 * HTTP calls for frontend.
 */
@Configuration
@EnableWebSocketMessageBroker
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    /*
    Register the end points via STOMP
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        //set the endpoint to http://localhost:8080/ws and allowed origins as everything
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    /*
    This function sets all the subscription endpoints for the usage within STOMP and Spring.
    There is the http://localhost:8080/user/{username} which can have "/topic/notifications" or
    "/queue/notifications" added to it for certain Notifications objects and their functioning.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        //send the necessary "app" prefix
        registry.setApplicationDestinationPrefixes("/app");
        //set the different subscription services (topic and queue) and create the task scheduler to help process the Notifications
        registry.enableSimpleBroker("/topic", "/queue").setTaskScheduler(taskScheduler());
        //set the necessary "user" prefix
        registry.setUserDestinationPrefix("/user");
    }

    /*
    This function configures the client username and connection to make sure they connect properly.
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        //create a new interceptor for configuring the inbounds
        registration.interceptors(new ChannelInterceptor() {
            //before the send of confirmation
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                //find the accessor header from the message
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                //if the accessor does exist and the command is CONNECT
                if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    //find the username via parsing the header into it's first one (which should be username)
                    String username = accessor.getFirstNativeHeader("username");
                    //if the username does exist
                    if (username != null) {
                        //log that the connect was accepted with a present username
                        log.info("CONNECT accepted for username: {}", username);
                        //store the in-session attributes
                        accessor.getSessionAttributes().put("username", username);

                        //CRITICAL: set the simpUser registry with a Principal object to track active and online users
                        accessor.setUser(() -> username);
                        //log that the Principal object was set for the user
                        log.info("User Principal set for: {}", username);
                    } else {
                        //if there is no username found, a connection was still received but the person doesn't contain a username
                        log.warn("CONNECT received without username header");
                    }
                }
                //return the message sent for parsing and interpretation
                return message;
            }
        });
    }

    /*
    Create a new TaskSchedule object to help keep track of people active and using the service.
     */
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.setPoolSize(10);
        taskScheduler.setThreadNamePrefix("stomp-");
        taskScheduler.initialize();
        return taskScheduler;
    }
}

