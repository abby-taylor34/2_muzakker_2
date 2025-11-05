package com.mimicry.Lobbies;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Service.GameSessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

/**
 * Listens for WebSocket disconnection events and updates the active game session accordingly.
 *
 * When a player disconnects from a WebSocket session, this listener retrieves their
 * {@code gameId} and {@code playerId} from session attributes and marks them as disconnected
 * within the corresponding {@link GameSession}.
 *
 * Author: Anna Hlusak
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LobbyWebSocketEventListener {

    private final GameSessionManager sessionManager;

    /**
     * Handles WebSocket disconnection events and notifies the relevant game session.\
     *
     * This ensures that the player's state (such as connection status) is properly
     * updated in real time when they unexpectedly leave the game.
     *
     * @param event the {@link SessionDisconnectEvent} triggered when a WebSocket session closes
     */
    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        Long gameId = (Long) headerAccessor.getSessionAttributes().get("gameId");
        Long playerId = (Long) headerAccessor.getSessionAttributes().get("playerId");

        if (gameId != null && playerId != null) {
            GameSession session = sessionManager.getSession(gameId);
            if (session != null) {
                session.handleDisconnect(playerId);
                log.info("Player {} disconnected from game {}", playerId, gameId);
            }
        }
    }
}