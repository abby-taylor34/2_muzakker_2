package com.mimicry.Game;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyToGame.GameWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

ipackage com.mimicry.Game;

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

    /** WebSocket handler for broadcasting messages to connected game clients. */
    private static GameWebSocketHandler wsHandler;

    /** Repository for persisting and retrieving {@link Game} entities. */
    private final GameRepository gameRepository;

    /**
     * Constructs a {@code GameManager} and initializes WebSocket and repository dependencies.
     *
     * @param wsHandler the handler responsible for managing game WebSocket connections
     * @param gameRepository the repository for saving and retrieving {@link Game} data
     */
    public GameManager(GameWebSocketHandler wsHandler, GameRepository gameRepository) {
        GameManager.wsHandler = wsHandler;
        this.gameRepository = gameRepository;
    }

    /**
     * Creates and registers a new {@link GameSession} for the specified {@link Game}.
     *
     * @param game the game entity representing this session
     * @param players the list of participants in the lobby
     * @return the newly created {@link GameSession}
     */
    public static GameSession createGame(Game game, List<LobbyParticipants> players) {
        GameSession gameSession = new GameSession(game, players);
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
        return activeGames.get(gameId);
    }

    /**
     * Removes a game session from the active sessions map.
     *
     * @param gameId the ID of the game to remove
     */
    public static void removeGame(Long gameId) {
        activeGames.remove(gameId);
        log.info("Removed game session for game ID: {}", gameId);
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
