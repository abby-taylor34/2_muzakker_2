package com.mimicry.Game.Domain;

import lombok.Data;

import com.mimicry.Lobbies.LobbiesDTOs.Position;
import lombok.Data;
import java.time.Instant;

/**
 * Contains information about the player while they are in a respective game,
 * including their present HP, XP, and position.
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

    public PlayerSessionData(Long playerId, String username, Position initialPosition) {
        this.playerId = playerId;
        this.username = username;
        this.position = initialPosition;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void markDisconnected() {
        this.connected = false;
        this.disconnectedAt = Instant.now();
    }

    public boolean canReconnect() {
        if (connected || disconnectedAt == null) return false;
        long secondsDisconnected = Instant.now().getEpochSecond() - disconnectedAt.getEpochSecond();
        return secondsDisconnected < 30;
    }
}
