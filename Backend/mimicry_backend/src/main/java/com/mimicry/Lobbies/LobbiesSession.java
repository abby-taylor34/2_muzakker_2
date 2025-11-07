package com.mimicry.Lobbies;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Represents an active in-memory session for a lobby currently hosted in the system.
 *
 * This class is not persisted in the database — it exists only while a lobby is active
 * to manage real-time player connections and message broadcasting.
 *
 * Each {@code LobbiesSession} instance corresponds to a single {@link Lobbies} entity
 * and stores the active WebSocket connections (or similar communication handlers)
 * for each participating player.
 *
 * Thread-safe operations are provided through a {@link ConcurrentHashMap}, allowing
 * multiple players to connect or disconnect simultaneously without data inconsistency.
 *
 * Usage Example:
 * LobbiesSession session = new LobbiesSession(lobbyEntity);
 * session.addPlayer(playerId, message -> socket.send(message));
 * session.broadcastToAll("Player joined the lobby!");
 *
 * Author: Anna Hlusak
 * Date: 10/03/2025
 */
public class LobbiesSession {

    /** The lobby entity associated with this session. */
    private final Lobbies lobbyEntity;

    /**
     * A map of active player IDs to their respective message-sending functions.
     * Each {@link Consumer} accepts an object (typically a serialized message or DTO)
     * to send to the connected player.
     */
    private final Map<Long, Consumer<Object>> playerSockets = new ConcurrentHashMap<>();

    /**
     * Constructs a new session for the specified lobby.
     *
     * @param lobbyEntity The {@link Lobbies} entity this session represents.
     */
    public LobbiesSession(Lobbies lobbyEntity) {
        this.lobbyEntity = lobbyEntity;
    }

    /**
     * Registers a player connection in this lobby session.
     *
     * @param userId The ID of the player being added.
     * @param sendFunction A function used to send messages to that player.
     */
    public void addPlayer(Long userId, Consumer<Object> sendFunction) {
        playerSockets.put(userId, sendFunction);
    }

    /**
     * Removes a player from the lobby session.
     *
     * @param userId The ID of the player being removed.
     */
    public void removePlayer(Long userId) {
        playerSockets.remove(userId);
    }

    /**
     * Sends a message to all connected players in the lobby.
     *
     * @param message The message object to broadcast to all players.
     */
    public void broadcastToAll(Object message) {
        playerSockets.values().forEach(send -> send.accept(message));
    }

    /**
     * Retrieves the {@link Lobbies} entity that this session is managing.
     *
     * @return The associated lobby entity.
     */
    public Lobbies getLobbyEntity() {
        return lobbyEntity;
    }
}
