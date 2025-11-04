package com.mimicry.Game.Domain;

import com.mimicry.Lobbies.LobbiesDTOs.Position;

/**
 * Author: Anna Hlusak
 *
 * Contains an interface of the game's identity.
 */
public interface GameEntity {
    String getId();
    Position getPosition();
}
