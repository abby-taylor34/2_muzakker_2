package com.mimicry.LobbyToGame;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class LTG_WebSocketConfig implements WebSocketConfigurer {
    private final LobbyWebSocketHandler lobbyHandler;
    private final GameWebSocketHandler gameHandler;

    public LTG_WebSocketConfig(LobbyWebSocketHandler lobbyHandler, GameWebSocketHandler gameHandler) {
        this.lobbyHandler = lobbyHandler;
        this.gameHandler = gameHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(lobbyHandler, "/ws/lobby").setAllowedOrigins("*");
        registry.addHandler(gameHandler, "/ws/game").setAllowedOrigins("*");
    }
}