package com.mimicry.Game.Service;

import com.mimicry.Game.Domain.ActiveGameState;
import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Domain.PlayerSessionData;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesDTOs;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Creates and tracks a game upon exiting the lobby room.
 *
 * Author: Anna Hlusak
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameSessionManager {

    private final Map<Long, GameSession> activeSessions = new ConcurrentHashMap<>();

    public GameSession createSession(Long gameId, List<LobbyParticipants> participants, int roundDurationSeconds) {
        ActiveGameState session = new ActiveGameState(gameId, roundDurationSeconds);

        // Convert LobbyParticipants to PlayerSessionData
        List<PlayerSessionData> playerDataList = participants.stream()
                .map(lp -> new PlayerSessionData(
                        lp.getUser().getId(),
                        lp.getUser().getUsername(),
                        new LobbiesDTOs.Position(0, 0)
                ))
                .toList();

        session.initializeGame(playerDataList);
        activeSessions.put(gameId, session);

        log.info("Created game session {} with {} players", gameId, participants.size());
        return session;
    }

    public GameSession getSession(Long gameId) {
        return activeSessions.get(gameId);
    }

    public void endSession(Long gameId) {
        GameSession session = activeSessions.remove(gameId);
        if (session != null) {
            log.info("Ended game session {}", gameId);
        }
    }

    public boolean isSessionActive(Long gameId) {
        GameSession session = activeSessions.get(gameId);
        return session != null && session.isActive();
    }

    public Map<Long, GameSession> getAllActiveSessions() {
        return new ConcurrentHashMap<>(activeSessions);
    }
}