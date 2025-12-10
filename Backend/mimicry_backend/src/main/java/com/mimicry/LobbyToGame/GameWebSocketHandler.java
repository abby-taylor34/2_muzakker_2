package com.mimicry.LobbyToGame;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimicry.Game.GameSession;
import com.mimicry.Game.GameManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Author: Anna Hlusak
 * Date: 11/06/2025
 *
 * GameWebSocketHandlerhandles WebSocket communication between the
 * frontend client and the server for in-game events such as player movement,
 * attacks, and chest interactions.
 *
 * Each connected WebSocket session is associated with a user and a game.
 * Messages are received from the client, deserialized, and routed to the
 * appropriate {@link GameSession}. Updates are then broadcasted to all
 * connected players in the same game session.
 */
@Slf4j
@Component
public class GameWebSocketHandler implements WebSocketHandler {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionToGame = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionToUser = new ConcurrentHashMap<>();

    /**
     * Called when a new WebSocket connection is established.
     *
     * @param session The WebSocket session representing the connected client.
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        log.info("Game WS connected: {}", session.getId());
    }

    /**
     * Handles incoming WebSocket messages from the client.
     * Supported actions include:
     *     move – Updates player position and broadcasts to others.
     *     attack – Executes player attack on a monster.
     *     open_chest – Handles chest interaction events.
     *     start_game – Starts the game session.
     *
     * @param session The WebSocket session that sent the message.
     * @param message The message payload from the client, in JSON format.
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        try {
            Map<String, Object> payload = mapper.readValue((String) message.getPayload(), Map.class);
            String action = (String) payload.get("action");
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long gameId = Long.valueOf(payload.get("gameId").toString());

            // Track mappings for session <-> user/game
            sessionToGame.put(session.getId(), gameId);
            sessionToUser.put(session.getId(), userId);

            GameSession game = GameManager.getGame(gameId);
            if (game == null) {
                sendError(session, "Game not found");
                return;
            }

            switch (action) {
                case "move" -> {
                    Map<String, Number> pos = (Map<String, Number>) payload.get("position");
                    game.updatePlayerPosition(
                            userId,
                            new GameSession.Position(pos.get("x").floatValue(), pos.get("y").floatValue()),
                            ((Number) payload.get("direction")).intValue()
                    );

                    // Broadcast updated movement to all players in the same game
                    broadcastToGame(gameId, Map.of(
                            "type", "player_moved",
                            "playerId", userId,
                            "position", pos,
                            "direction", payload.get("direction")
                    ));
                }
                case "attack" -> {
                    Long targetId = Long.valueOf(payload.get("target").toString());
                    game.handlePlayerAttack(userId);
                }
                case "open_chest" -> game.handleChestOpen(userId, (String) payload.get("chestId"));
                case "start_game" -> game.startGame();
                default -> sendError(session, "Unknown action: " + action);
            }

        } catch (Exception e) {
            log.error("WS message error", e);
            sendError(session, "Invalid message");
        }
    }

    /**
     * Sends a message to all players currently in a specific game.
     *
     * @param gameId  The unique ID of the game session.
     * @param message The message data to broadcast (automatically serialized to JSON).
     */
    public void broadcastToGame(Long gameId, Map<String, Object> message) {
        sessions.forEach((sessionId, session) -> {
            if (gameId.equals(sessionToGame.get(sessionId))) {
                sendToSession(session, message);
            }
        });
    }

    /**
     * Sends a serialized JSON message to a single session.
     *
     * @param session The target WebSocket session.
     * @param data    The data object to send.
     */
    private void sendToSession(WebSocketSession session, Object data) {
        synchronized (session) { // ensures one send at a time
            try {
                session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
            } catch (IOException e) {
                log.error("Send error", e);
            }
        }
    }

    /**
     * Sends a standardized error message to the given session.
     *
     * @param session The WebSocket session.
     * @param error   The error description.
     */
    private void sendError(WebSocketSession session, String error) {
        sendToSession(session, Map.of("type", "error", "message", error));
    }

    /**
     * Called when a WebSocket connection is closed.
     * Cleans up references from all internal maps.
     *
     * @param session The closed WebSocket session.
     * @param status  The close status (reason code and message).
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = sessionToUser.get(session.getId());
        Long gameId = sessionToGame.get(session.getId());

        sessions.remove(session.getId());
        sessionToGame.remove(session.getId());
        sessionToUser.remove(session.getId());

        log.info("Game WS disconnected: {}", session.getId());

        if (userId != null && gameId != null) {
            GameSession game = GameManager.getGame(gameId);
            if (game != null) {
                // Remove player from the game session
                game.removePlayer(userId);

                // Broadcast to all other players that this player left
                broadcastToGame(gameId, Map.of(
                        "type", "player_left",
                        "playerId", userId
                ));
            }
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {}
    @Override
    public boolean supportsPartialMessages() { return false; }
}
