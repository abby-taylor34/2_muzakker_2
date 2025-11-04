package com.mimicry.Game.Domain;

import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.Data;

/**
 * Represents a player’s state within the game world.
 */
@Data
public class PlayerState {
    private Long userId;
    private LobbiesDTOs.Position position;
    private String direction = "DOWN";
    private boolean alive = true;
    private int health = 100;
}
