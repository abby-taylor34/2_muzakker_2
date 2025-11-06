package com.mimicry.Game.Domain;

import com.mimicry.Lobbies.LobbiesDTOs.Position;

/**
 * Defines the core identity and spatial representation of any in-game entity.
 *
 * All objects that exist within the game world—such as players, chests, or monsters—
 * should implement this interface to provide a consistent way of referencing
 * their unique identifier and spatial position on the map.
 *
 * Purpose:
 *     Ensures that all in-game entities can be uniquely identified via {@link #getId()}.
 *     Allows the game engine to access an entity’s current location using {@link #getPosition()}.
 *     Supports polymorphic operations for collision detection, interaction logic, and state updates.
 *
 * Typical Implementations:
 *     {@code PlayerSessionData} — represents an active player’s state and position.
 *     {@code Chest} — represents collectible or interactable objects on the map.
 *     {@code Monster} — represents NPC enemies or creatures within the game world.
 *
 * Author: Anna Hlusak
 */
public interface GameEntity {
    String getId();
    Position getPosition();
}
