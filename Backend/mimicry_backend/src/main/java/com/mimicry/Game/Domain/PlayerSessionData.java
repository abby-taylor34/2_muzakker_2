package com.mimicry.Game.Domain;

import lombok.Data;

import com.mimicry.Lobbies.LobbiesDTOs.Position;
import lombok.Data;

import java.time.Duration;
import java.time.Instant;

/**
 * Represents the runtime session data of a player within a specific game instance.
 *
 * This class tracks all essential information related to a player's in-game state,
 * including health, experience, connection status, and current position. It is
 * primarily used by {@link GameSession} instances to manage player interactions
 * and lifecycle events in a thread-safe manner.
 *
 * Core responsibilities include:
 *   Tracking position and facing direction for movement or interactions
 *   Storing current HP and XP progress
 *   Handling disconnects and reconnection eligibility
 *   Representing per-player runtime data for active sessions
 *
 * Instances of this class are typically stored within a {@code ConcurrentHashMap}
 * inside the {@link GameSession}.
 *
 * Author: Anna Hlusak
 */
@Data
public class PlayerSessionData {
    private Long playerId;
    private String username;

    private Position position;
    private int direction = 2;

    private int hp = 100;
    private int xp = 0;

    private boolean connected = true;
    private Instant disconnectedAt;
    private String sessionId;

    private Instant lastAttackTime;
    private static final long ATTACK_COOLDOWN_MS = 1000;

    /**
     * Constructs a new player session record.
     *
     * @param playerId        unique player identifier
     * @param username        display name of the player
     * @param initialPosition starting position in the game world
     */
    public PlayerSessionData(Long playerId, String username, Position initialPosition) {
        this.playerId = playerId;
        this.username = username;
        this.position = initialPosition;
    }

    /**
     * Checks whether the player is alive.
     *
     * @return {@code true} if HP is above zero; otherwise {@code false}
     */
    public boolean isAlive() {
        return hp > 0;
    }

    /**
     * Checks if player can attack based on cooldown timer.
     * Prevents attack spam by enforcing 1-second delay between attacks.
     *
     * @return {@code true} if cooldown has expired; otherwise {@code false}
     */
    public boolean canAttack() {
        if (lastAttackTime == null) return true;
        long msSinceLastAttack = Duration.between(lastAttackTime, Instant.now()).toMillis();
        return msSinceLastAttack >= ATTACK_COOLDOWN_MS;
    }

    /**
     * Records that the player has attacked, starting the cooldown timer.
     * Should be called immediately after processing an attack action.
     */
    public void recordAttack() {
        this.lastAttackTime = Instant.now();
    }

    /**
     * Marks the player as disconnected and records the disconnection timestamp.
     */
    public void markDisconnected() {
        this.connected = false;
        this.disconnectedAt = Instant.now();
    }

    /**
     * Determines whether the player can reconnect based on the elapsed
     * disconnection duration.
     *
     * A player can reconnect if:
     *   They were previously disconnected
     *   They attempt to reconnect within 30 seconds
     *
     * @return {@code true} if reconnection is allowed; otherwise {@code false}
     */
    public boolean canReconnect() {
        if (connected || disconnectedAt == null) return false;
        long secondsDisconnected = Instant.now().getEpochSecond() - disconnectedAt.getEpochSecond();
        return secondsDisconnected < 30;
    }
}
