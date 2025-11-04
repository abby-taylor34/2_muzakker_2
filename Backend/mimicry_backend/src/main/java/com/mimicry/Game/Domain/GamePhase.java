package com.mimicry.Game.Domain;

public enum GamePhase {
    LOBBY_WAITING,    // In lobby, not started
    ALL_READY,        // Everyone ready
    GAME_STARTING,    // Countdown phase
    GAME_ACTIVE,      // Round in progress
    GAME_ENDING,      // Round finished, calculating
    RESULTS           // Showing summary
}