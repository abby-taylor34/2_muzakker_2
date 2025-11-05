package com.mimicry.Lobbies;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Service.GameSessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class LobbyWebSocketEventListener {

    private final GameSessionManager sessionManager;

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