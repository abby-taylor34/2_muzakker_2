package com.mimicry.Game.Domain.Enums;

/**
 * Represents where you are in the game’s lifecycle flow — it’s state within a single game session.
 * Tracks the phases of a game from lobby -> active game -> end of game -> result summary.
 *
 * Author: Anna Hlusak
 */
public enum GamePhase {
    LOBBY_WAITING,    // In lobby, not started
//    ALL_READY,        // Everyone ready
//    GAME_STARTING,    // Countdown phase
    GAME_ACTIVE,      // Round in progress
    GAME_ENDING,      // Round finished, calculating
    RESULTS           // Showing summary
}