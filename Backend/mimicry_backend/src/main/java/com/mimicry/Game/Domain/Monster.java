package com.mimicry.Game.Domain;

import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.Data;

/**
 * Represents an enemy monster in the game world.
 *
 * Author: Anna Hlusak
 */
@Data
public class Monster implements GameEntity {
    private String id;
    private LobbiesDTOs.Position position;
    private int health;
    private int xpReward;
}
