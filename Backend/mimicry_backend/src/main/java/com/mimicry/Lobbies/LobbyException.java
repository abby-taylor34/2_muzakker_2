package com.mimicry.Lobbies;

/**
 * Base exception class for all lobby-related runtime errors.
 *
 * These exceptions are thrown to indicate various issues that can occur while managing
 * or interacting with lobbies (e.g., joining, starting, or accessing them).
 *
 * Author: Anna Hlusak
 */
public class LobbyException extends RuntimeException {

    /**
     * Constructs a new {@code LobbyException} with the specified detail message.
     *
     * @param message the detail message describing the cause of the exception
     */
    public LobbyException(String message) {
        super(message);
    }
}

/**
 * Exception thrown when a player attempts to join a lobby that has reached its maximum capacity.
 */
class LobbyFullException extends LobbyException {

    /**
     * Constructs a new {@code LobbyFullException} with a default message.
     */
    public LobbyFullException() {
        super("Lobby is full");
    }
}

/**
 * Exception thrown when a specified lobby cannot be found in the repository.
 */
class LobbyNotFoundException extends LobbyException {

    /**
     * Constructs a new {@code LobbyNotFoundException} with a default message.
     */
    public LobbyNotFoundException() {
        super("Lobby not found");
    }
}

/**
 * Exception thrown when a user attempts an unauthorized or invalid action
 * related to a lobby (e.g., trying to modify a lobby they don’t own).
 */
class LobbyAccessException extends LobbyException {

    /**
     * Constructs a new {@code LobbyAccessException} with the specified detail message.
     *
     * @param message the detail message describing the cause of the access violation
     */
    public LobbyAccessException(String message) {
        super(message);
    }
}