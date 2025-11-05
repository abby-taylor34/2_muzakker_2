package com.mimicry.Game.Domain.Entities;

import com.mimicry.Game.Domain.GameEntity;
import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.Data;

/**
 * Represents a collectible chest in the game world.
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
