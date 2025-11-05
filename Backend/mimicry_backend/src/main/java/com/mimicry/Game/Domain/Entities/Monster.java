package com.mimicry.Game.Domain.Entities;

import com.mimicry.Game.Domain.GameEntity;
import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.Data;

/**
 * Represents an enemy monster as an entity in the game world,
 * including its id, position within the session map, their hp,
 * and the XP they drop upon.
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
