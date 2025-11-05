package com.mimicry.Game.Domain.Entities;

import com.mimicry.Game.Domain.GameEntity;
import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.Data;

/**
 * Represents a collectible chest as an entity in the game world,
 * including its id, position within the session map, whether it's
 * a common or main chest, and whether or not it's open.
 *
 * Author: Anna Hlusak
 */
@Data
public class Chest implements GameEntity {
    private String id;
    private LobbiesDTOs.Position position;
    private ChestType type;
    private boolean opened = false;

    public enum ChestType {
        SMALL, MAIN
    }
}
