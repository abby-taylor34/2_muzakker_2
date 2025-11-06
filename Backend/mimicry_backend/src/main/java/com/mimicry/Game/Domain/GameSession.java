package com.mimicry.Game.Domain;

import com.mimicry.Game.Domain.Enums.GamePhase;
import com.mimicry.Lobbies.LobbiesDTOs.Position;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents the core runtime state and lifecycle logic of an active game session.
 *
 * This abstract class defines the base structure for all game sessions, including:
 *   Tracking player connections and in-game progress
 *   Managing phase transitions (lobby → active → ending → results)
 *   Handling player movement, range detection, and reconnection logic
 *   Tracking round timing and XP accumulation
 *
 * Concrete implementations should define specific game logic such as entity handling,
 * interaction checks, and state serialization for frontend synchronization.
 *
 * Lifecycle overview:
 *   Initialize players with {@link #initializeGame(List)}
 *   Start the game via {@link #start()}
 *   Regularly invoke {@link #tick()} to process updates
 *   Automatically transition to {@link GamePhase#GAME_ENDING} when the round timer expires
 *
 * Thread-safe operations are ensured through the use of {@link ConcurrentHashMap} for player management.

 * Author: Anna Hlusak
 */
@Slf4j
@Getter
public abstract class GameSession {
    protected final Long gameId;
    protected final Map<Long, PlayerSessionData> players = new ConcurrentHashMap<>();
    protected GamePhase phase = GamePhase.LOBBY_WAITING;
    protected int tickCount = 0;
    protected Instant roundStartTime;
    protected Instant roundEndTime;
    protected final int roundDurationSeconds;

    /**
     * Constructs a new game session.
     *
     * @param gameId unique identifier of the game
     * @param roundDurationSeconds round length in seconds
     */
    public GameSession(Long gameId, int roundDurationSeconds) {
        this.gameId = gameId;
        this.roundDurationSeconds = roundDurationSeconds;
    }

    /**
     * ABSTRACT METHODS, SEE THE ACTIVE GAME STATE SOFTWARE!
     *
     * @param participants
     */
    public abstract void initializeGame(List<PlayerSessionData> participants);
    public abstract void updatePlayerPosition(Long userId, Position position, int direction);
    public abstract GameEntity getEntity(String entityId);
    public abstract boolean isInRange(Long playerId, String targetId, float range);
    public abstract List<PlayerSessionData> findPlayersInRange(Long attackerId, float range);
    public abstract void checkInteractions(Long userId, Position position);
    public abstract Map<String, Object> getGameStateDTO();
    public abstract boolean isMainChestFound();
    public abstract Long getMainChestFinder();

    /** Marks the start of a game round and transitions the session to {@link GamePhase#GAME_ACTIVE}. **/
    public void start() {
        this.phase = GamePhase.GAME_ACTIVE;
        this.roundStartTime = Instant.now();
        log.info("Game {} started", gameId);
    }

    /** Advances the game by one tick, updating XP and checking round timers. **/
    public void tick() {
        if (phase != GamePhase.GAME_ACTIVE) return;
        tickCount++;

        long elapsedSeconds = Instant.now().getEpochSecond() - roundStartTime.getEpochSecond();
        if (elapsedSeconds >= roundDurationSeconds) endRound();
    }

    /** Ends the current round and transitions to {@link GamePhase#GAME_ENDING}. **/
    private void endRound() {
        this.phase = GamePhase.GAME_ENDING;
        this.roundEndTime = Instant.now();
        log.info("Game {} ended at tick {}", gameId, tickCount);
    }

    /** Marks a player as disconnected without removing them from the session. **/
     public void handleDisconnect(Long playerId) {
        PlayerSessionData player = players.get(playerId);
        if (player != null) {
            player.markDisconnected();
            log.info("Player {} disconnected from game {}", playerId, gameId);
        }
    }

    /** Attempts to reconnect a previously disconnected player to the session. **/
    public boolean reconnectPlayer(Long playerId, String sessionId) {
        PlayerSessionData player = players.get(playerId);
        if (player == null || !player.canReconnect()) {
            return false;
        }
        player.setConnected(true);
        player.setDisconnectedAt(null);
        player.setSessionId(sessionId);
        log.info("Player {} reconnected to game {}", playerId, gameId);
        return true;
    }

    /** Calculates final XP for all connected players at the end of the game. Disconnected players are given zero XP. **/
    public Map<Long, Integer> calculateFinalXP() {
        Map<Long, Integer> finalXp = new HashMap<>();
        players.forEach((id, p) -> finalXp.put(id, p.isConnected() ? p.getXp() : 0));
        return finalXp;
    }

    /** @return {@code true} if the game is currently active */
    public boolean isActive() { return phase == GamePhase.GAME_ACTIVE; }

    /** @return {@code true} if the game has ended or is in result phase */
    public boolean isEnded() { return phase == GamePhase.GAME_ENDING || phase == GamePhase.RESULTS; }
}
