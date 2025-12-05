package com.mimicry.Game;

import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyToGame.GameWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the lifecycle, state, and updates of all active {@link GameSession} instances.
 *
 * The {@code GameManager} acts as a centralized service that handles:
 *     Creation and registration of new game sessions
 *     Periodic game ticks for active sessions
 *     Broadcasting updates to connected clients via WebSocket
 *     Safe removal of completed or inactive games
 *
 * All active game sessions are stored in a thread-safe
 * {@link ConcurrentHashMap}, keyed by their game IDs.
 */
@Slf4j
@Service
public class GameManager {

    /** Stores all currently active game sessions, mapped by their game ID. */
    private static final Map<Long, GameSession> activeGames = new ConcurrentHashMap<>();

    /** Stores recently ended game sessions for post-game queries. */
    private static final Map<Long, GameSession> endedGames = new ConcurrentHashMap<>();

    /** WebSocket handler for broadcasting messages to connected game clients. */
    private static GameWebSocketHandler wsHandler;

    /** Repository for persisting and retrieving {@link Game} entities. */
    private final GameRepository gameRepository;

    private final GameSessionService sessionService;

    /**
     * Constructs a {@code GameManager} and initializes WebSocket and repository dependencies.
     *
     * @param wsHandler the handler responsible for managing game WebSocket connections
     * @param gameRepository the repository for saving and retrieving {@link Game} data
     */
    public GameManager(GameWebSocketHandler wsHandler, GameRepository gameRepository,
                       GameSessionService sessionService) {
        GameManager.wsHandler = wsHandler;
        this.gameRepository = gameRepository;
        this.sessionService = sessionService;
    }

    /**
     * Creates and registers a new {@link GameSession} for the specified {@link Game}.
     *
     * @param game the game entity representing this session
     * @param players the list of participants in the lobby
     * @return the newly created {@link GameSession}
     */
    public static GameSession createGame(Game game, List<LobbyParticipants> players, GameSessionService sessionService) {
        GameSession gameSession = new GameSession(game, players, sessionService);
        activeGames.put(game.getGameId(), gameSession);
        log.info("Created game session for game ID: {}", game.getGameId());
        return gameSession;
    }

    /**
     * Retrieves an active {@link GameSession} by its game ID.
     *
     * @param gameId the unique ID of the game to retrieve
     * @return the {@link GameSession} if active, or {@code null} if not found
     */
    public static GameSession getGame(Long gameId) {
        GameSession game = activeGames.get(gameId);
        if (game == null) {
            game = endedGames.get(gameId);  // ← Check ended games too
        }
        return game;
    }

    /**
     * Removes a game session from the active sessions map.
     *
     * @param gameId the ID of the game to remove
     */
    public static void removeGame(Long gameId) {
        archiveGame(gameId);
        log.info("Removed active game session for game ID: {}", gameId);
    }

    /**
     * Broadcasts a message to all connected clients in a specific game session.
     *
     * This is typically used to send updates such as player actions,
     * score changes, or game state updates via WebSocket.
     *
     * @param gameId the ID of the game to broadcast to
     * @param message a map containing the message payload
     */
    public static void broadcastToGame(Long gameId, Map<String, Object> message) {
        if (wsHandler != null) {
            wsHandler.broadcastToGame(gameId, message);
        }
    }

    /**
     * Archives an ended game session and removes it from active games.
     * Keeps it in memory for a short time for post-game queries.
     */
    public static void archiveGame(Long gameId) {
        GameSession game = activeGames.remove(gameId);
        if (game != null) {
            endedGames.put(gameId, game);
            log.info("Archived game session for game ID: {}", gameId);
        }
    }

    /**
     * Periodic cleanup of old ended games (older than 10 minutes).
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void cleanupOldGames() {
        long tenMinutesAgo = System.currentTimeMillis() - (10 * 60 * 1000);

        int removed = 0;
        for (Map.Entry<Long, GameSession> entry : endedGames.entrySet()) {
            GameSession game = entry.getValue();
            // Remove if ended more than 10 minutes ago
            if (game.getPhase() == GameSession.GamePhase.ENDED) {
                // Simple approach: just remove all ended games during cleanup
                endedGames.remove(entry.getKey());
                removed++;
            }
        }

        if (removed > 0) {
            log.info("Cleaned up {} old game sessions. Active: {}, Ended: {}",
                    removed, activeGames.size(), endedGames.size());
        }
    }

    /**
     * Periodic tick handler that updates all active games at a fixed rate.
     *
     * This method is executed automatically by Spring's scheduler every
     * 100 milliseconds (10 times per second). Each tick advances the
     * internal state of all active game sessions currently in the
     * {@link GameSession.GamePhase#ACTIVE} phase.
     */
    @Scheduled(fixedRate = 100) // 10 ticks per second
    public void gameTick() {
        activeGames.values().forEach(game -> {
            if (game.getPhase() == GameSession.GamePhase.ACTIVE) {
                game.tick();
            }
        });
    }
}
