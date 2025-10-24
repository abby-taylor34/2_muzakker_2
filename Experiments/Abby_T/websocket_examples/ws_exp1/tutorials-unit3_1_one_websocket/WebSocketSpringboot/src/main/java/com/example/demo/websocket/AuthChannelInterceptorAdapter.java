package com.example.demo.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class AuthChannelInterceptorAdapter implements ChannelInterceptor {
    private static final Logger log = LoggerFactory.getLogger(AuthChannelInterceptorAdapter.class);

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        Principal principal = accessor.getUser();
        if (principal != null){
            log.info("Inbound message from user: " + principal.getName());
        }else{
            log.info("Inbound message with no user principal");
        }

        return message;
    }
}
