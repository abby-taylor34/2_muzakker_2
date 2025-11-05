package com.mimicry.Lobbies;

/**
 * Classes responsible for catching any straightforward errors in relation to lobbies.
 *
 * Author: Anna Hlusak
 */
public class LobbyException extends RuntimeException {
    public LobbyException(String message) {
        super(message);
    }
}

class LobbyFullException extends LobbyException {
    public LobbyFullException() {
        super("Lobby is full");
    }
}

class LobbyNotFoundException extends LobbyException {
    public LobbyNotFoundException() {
        super("Lobby not found");
    }
}

class LobbyAccessException extends LobbyException {
    public LobbyAccessException(String message) {
        super(message);
    }
}