package com.mimicry.LobbyToGame;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket configuration class that registers and enables all WebSocket endpoints
 * used for lobby management and in-game communication within the Mimicry system.
 *
 * This configuration sets up two distinct WebSocket endpoints:
 *     /ws/lobby — Handles all real-time interactions within game lobbies,
 *     such as joining, leaving, ready status updates, and lobby broadcasts.
 *     /ws/game — Handles real-time in-game events, including player
 *     movements, attacks, interactions, and broadcasts during active game sessions.
 *
 * Integration
 * The {@link LobbyWebSocketHandler} and {@link GameWebSocketHandler} components are injected
 * automatically via Spring’s dependency injection and define the specific message-handling logic
 * for each endpoint.
 *
 * Example client connections:
 * const lobbySocket = new WebSocket("ws://localhost:8080/ws/lobby");
 * const gameSocket = new WebSocket("ws://localhost:8080/ws/game");
 *
 * Author: Anna Hlusak
 */
@Configuration
@EnableWebSocket
public class LTG_WebSocketConfig implements WebSocketConfigurer {

    private final LobbyWebSocketHandler lobbyHandler;
    private final GameWebSocketHandler gameHandler;

    /**
     * Constructs a new {@code LTG_WebSocketConfig} with the provided handlers
     * for lobby and game WebSocket connections.
     *
     * @param lobbyHandler the handler responsible for managing lobby-related WebSocket events
     * @param gameHandler  the handler responsible for managing in-game WebSocket events
     */
    public LTG_WebSocketConfig(LobbyWebSocketHandler lobbyHandler, GameWebSocketHandler gameHandler) {
        this.lobbyHandler = lobbyHandler;
        this.gameHandler = gameHandler;
    }

    /**
     * Registers the WebSocket handlers and their corresponding endpoint URLs.

     * This method maps:
     *     {@code /ws/lobby} → {@link LobbyWebSocketHandler}
     *     {@code /ws/game} → {@link GameWebSocketHandler}
     *
     * @param registry the registry used to register and configure WebSocket handlers
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(lobbyHandler, "/ws/lobby").setAllowedOrigins("*");
        registry.addHandler(gameHandler, "/ws/game").setAllowedOrigins("*");
    }
}
