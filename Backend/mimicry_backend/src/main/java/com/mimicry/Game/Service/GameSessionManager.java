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
 * Manages the lifecycle of all active game sessions in memory. This includes
 * creating, retrieving, and removing active sessions once a lobby transitions
 * into gameplay. The manager serves as the central access point for
 * currently running game instances.
*
 * Author: Anna Hlusak
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameSessionManager {

    private final Map<Long, GameSession> activeSessions = new ConcurrentHashMap<>();

    /**
     * Creates a new active game session for the given game and players.
     * Initializes the session state and registers it for tracking.
     *
     * @param gameId the unique identifier of the game
     * @param participants the list of players from the lobby
     * @param roundDurationSeconds the total round time in seconds
     * @return the newly created {@link GameSession}
     */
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

    /**
     * Retrieves an active game session by its ID.
     *
     * @param gameId the game identifier
     * @return the corresponding {@link GameSession}, or null if not found
     */
    public GameSession getSession(Long gameId) {
        return activeSessions.get(gameId);
    }

    /**
     * Ends and removes a game session from memory once it has concluded.
     *
     * @param gameId the game identifier
     */
    public void endSession(Long gameId) {
        GameSession session = activeSessions.remove(gameId);
        if (session != null) {
            log.info("Ended game session {}", gameId);
        }
    }

    /**
     * Checks whether a session is currently active.
     *
     * @param gameId the game identifier
     * @return true if the session exists and is in an active phase
     */
    public boolean isSessionActive(Long gameId) {
        GameSession session = activeSessions.get(gameId);
        return session != null && session.isActive();
    }

    /**
     * Returns a snapshot of all currently active game sessions.
     *
     * @return a map of game IDs to their corresponding {@link GameSession} objects
     */
    public Map<Long, GameSession> getAllActiveSessions() {
        return new ConcurrentHashMap<>(activeSessions);
    }
}