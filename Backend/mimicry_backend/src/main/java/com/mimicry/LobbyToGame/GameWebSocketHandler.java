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
 * Comment need to be added
 */
@Slf4j
@Component
public class GameWebSocketHandler implements WebSocketHandler {
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionToGame = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionToUser = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        log.info("Game WS connected: {}", session.getId());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        try {
            Map<String, Object> payload = mapper.readValue((String) message.getPayload(), Map.class);
            String action = (String) payload.get("action");
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long gameId = Long.valueOf(payload.get("gameId").toString());

            // Track user/game for this session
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
                    game.updatePlayerPosition(userId,
                            new GameSession.Position(pos.get("x").floatValue(), pos.get("y").floatValue()),
                            ((Number) payload.get("direction")).intValue());

                    // Broadcast movement to all players
                    broadcastToGame(gameId, Map.of(
                            "type", "player_moved",
                            "playerId", userId,
                            "position", pos,
                            "direction", payload.get("direction")
                    ));
                }
                case "attack" ->
                        game.handleAttack(userId, (String) payload.get("monsterId"));
                case "open_chest" ->
                        game.handleChestOpen(userId, (String) payload.get("chestId"));
                case "start_game" ->
                        game.startGame();
            }

        } catch (Exception e) {
            log.error("WS message error", e);
            sendError(session, "Invalid message");
        }
    }

    public void broadcastToGame(Long gameId, Map<String, Object> message) {
        sessions.forEach((sessionId, session) -> {
            if (gameId.equals(sessionToGame.get(sessionId))) {
                sendToSession(session, message);
            }
        });
    }

    private void sendToSession(WebSocketSession session, Object data) {
        try {
            session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
        } catch (IOException e) {
            log.error("Send error", e);
        }
    }

    private void sendError(WebSocketSession session, String error) {
        sendToSession(session, Map.of("type", "error", "message", error));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        sessionToGame.remove(session.getId());
        sessionToUser.remove(session.getId());
        log.info("Game WS disconnected: {}", session.getId());
    }

    @Override public void handleTransportError(WebSocketSession session, Throwable exception) {}
    @Override public boolean supportsPartialMessages() { return false; }
}