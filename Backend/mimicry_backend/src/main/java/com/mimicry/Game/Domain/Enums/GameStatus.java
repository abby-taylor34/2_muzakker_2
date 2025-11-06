package com.mimicry.Game.Domain.Enums;

/**
 * Represents the meta or administrative state of the game session itself — how the
 * server or database would label it globally.
 *
 * Author: Anna Hlusak
 */
public enum GameStatus {
    PENDING,
    ACTIVE,
    COMPLETED,
    TERMINATED,
    CANCELLED;
}
