package com.mimicry.Game.Domain;

import com.mimicry.Game.Domain.Enums.GamePhase;
import com.mimicry.Lobbies.LobbiesDTOs.Position;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents the core runtime state and lifecycle management of an active game session.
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

    public GameSession(Long gameId, int roundDurationSeconds) {
        this.gameId = gameId;
        this.roundDurationSeconds = roundDurationSeconds;
    }

    // Abstract methods
    public abstract void initializeGame(List<PlayerSessionData> participants);
    public abstract void updatePlayerPosition(Long userId, Position position, int direction);
    public abstract GameEntity getEntity(String entityId);
    public abstract boolean isInRange(Long playerId, String targetId, float range);
    public abstract List<PlayerSessionData> findPlayersInRange(Long attackerId, float range);
    public abstract void checkInteractions(Long userId, Position position);
    public abstract Map<String, Object> getGameStateDTO();
    public abstract boolean isMainChestFound();
    public abstract Long getMainChestFinder();

    // Lifecycle methods
    public void start() {
        this.phase = GamePhase.GAME_ACTIVE;
        this.roundStartTime = Instant.now();
        log.info("Game {} started", gameId);
    }

    public void tick() {
        if (phase != GamePhase.GAME_ACTIVE) return;
        tickCount++;

        players.values().stream()
                .filter(PlayerSessionData::isConnected)
                .forEach(p -> p.setXp(p.getXp() + 1));

        long elapsedSeconds = Instant.now().getEpochSecond() - roundStartTime.getEpochSecond();
        if (elapsedSeconds >= roundDurationSeconds) endRound();
    }

    private void endRound() {
        this.phase = GamePhase.GAME_ENDING;
        this.roundEndTime = Instant.now();
        log.info("Game {} ended at tick {}", gameId, tickCount);
    }

    public void handleDisconnect(Long playerId) {
        PlayerSessionData player = players.get(playerId);
        if (player != null) player.markDisconnected();
    }

    public boolean reconnectPlayer(Long playerId, String sessionId) {
        PlayerSessionData player = players.get(playerId);
        if (player == null || !player.canReconnect()) return false;
        player.setConnected(true);
        player.setDisconnectedAt(null);
        player.setSessionId(sessionId);
        return true;
    }

    public Map<Long, Integer> calculateFinalXP() {
        Map<Long, Integer> finalXp = new HashMap<>();
        players.forEach((id, p) -> finalXp.put(id, p.isConnected() ? p.getXp() : 0));
        return finalXp;
    }

    public boolean isActive() { return phase == GamePhase.GAME_ACTIVE; }
    public boolean isEnded() { return phase == GamePhase.GAME_ENDING || phase == GamePhase.RESULTS; }
}
