package com.mimicry.Lobbies;

import com.mimicry.Game.Game;
import com.mimicry.Game.GameManager;
import com.mimicry.Game.GameRepository;
import com.mimicry.Game.GameSession;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.LobbyToGame.LobbyToGameService;
import com.mimicry.User.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Author: Anna Hlusak
 * Date: 10/03/2025, Edits: 11/06/2025
 *
 * LobbiesManager handles the core business logic for managing active and persistent
 * lobbies within the Mimicry backend. It supports joining, leaving, and managing players,
 * transitioning from a lobby into an active game session, and maintaining in-memory
 * {@link LobbiesSession} instances synchronized with the database.
 *
 * This service acts as the runtime layer between the {@link LobbiesRepository},
 * {@link LobbyParticipantsRepository}, and the {@link GameManager} for dynamic
 * session tracking and WebSocket broadcasting.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LobbiesManager {

    private final LobbiesRepository lobbiesRepo;
    private final GameRepository gameRepo;
    private final LobbyToGameService lobbyToGameService;
    private final LobbyParticipantsRepository participantsRepo;

    /** Stores active in-memory lobby sessions mapped by lobby ID. */
    private final Map<Long, LobbiesSession> activeLobbies = new ConcurrentHashMap<>();

    /**
     * Allows a user to join an existing lobby using a lobby code.
     * Validates that the lobby exists and is not full.
     *
     * @param lobbyCode The unique numeric code identifying the lobby.
     * @param userId    The ID of the joining user.
     * @return The {@link Lobbies} entity representing the joined lobby.
     * @throws RuntimeException if the lobby does not exist or is full.
     */
    public Lobbies joinLobby(int lobbyCode, Long userId) {
        Lobbies lobbyEntity = lobbiesRepo.findByLobbyCode(lobbyCode)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        // Ensure lobby has capacity
        long playerCount = participantsRepo.countByLobbyId(lobbyEntity.getId());
        if (playerCount >= 4) {
            throw new RuntimeException("Lobby full");
        }

        // Add player (mock User object used here for demonstration)
        LobbyParticipants participant = new LobbyParticipants(lobbyEntity, new User(userId, "username"));
        participantsRepo.save(participant);

        // Retrieve or create in-memory session
        LobbiesSession lobbySession = activeLobbies.computeIfAbsent(
                lobbyEntity.getId(),
                id -> new LobbiesSession(lobbyEntity)
        );

        log.info("Player {} joined lobby {}", userId, lobbyCode);
        return lobbyEntity;
    }

    /**
     * Allows a player to leave a lobby.
     * If the last player leaves, the lobby is deleted from both memory and the database.
     *
     * @param lobbyId The ID of the lobby being left.
     * @param userId  The ID of the leaving user.
     */
    public void leaveLobby(Long lobbyId, Long userId) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(participantsRepo::delete);

        // If empty, remove the lobby entirely
        long remaining = participantsRepo.countByLobbyId(lobbyId);
        if (remaining == 0) {
            activeLobbies.remove(lobbyId);
            lobbiesRepo.deleteById(lobbyId);
        }

        log.info("Player {} left lobby {}", userId, lobbyId);
    }

    /**
     * Updates a player's ready status within a lobby.
     *
     * @param lobbyId The ID of the lobby.
     * @param userId  The ID of the player.
     * @param ready   True if the player is ready; false otherwise.
     */
    public void setPlayerReady(Long lobbyId, Long userId, boolean ready) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(p -> {
                    p.setReady(ready);
                    participantsRepo.save(p);
                });
    }

    /**
     * Assigns a selected character to a player in the lobby.
     *
     * @param lobbyId   The ID of the lobby.
     * @param userId    The ID of the player.
     * @param character The identifier or decal name of the chosen character.
     */
    public void setPlayerCharacter(Long lobbyId, Long userId, String character) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(p -> {
                    p.setCharacterDecal(character);
                    participantsRepo.save(p);
                });
    }

    /**
     * Starts a new game session for a specific lobby.
     * Validates that the lobby exists and has the minimum required players.
     * Creates a new {@link Game} entity, persists it, and registers a
     * {@link GameSession} with {@link GameManager}.
     *
     * All connected players are notified via the lobby's WebSocket session.
     *
     * @param lobbyId The ID of the lobby initiating the game.
     * @throws RuntimeException if the lobby does not exist or lacks enough players.
     */
    public void startGame(Long lobbyId) {
        Lobbies lobbyEntity = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);

        if (players.size() < 2) {
            throw new RuntimeException("Need at least 2 players to start");
        }

        // Create and persist game entity
        Game game = new Game(lobbyEntity);
        game = gameRepo.save(game);

        // Create new active game session
        GameSession gameSession = GameManager.createGame(game, players);

        // Notify all lobby participants via WebSocket
        LobbiesSession lobbySession = activeLobbies.get(lobbyId);
        if (lobbySession != null) {
            lobbySession.broadcastToAll(Map.of(
                    "type", "game_starting",
                    "gameId", lobbyId,
                    "connectTo", "/ws/game"
            ));
        }

        log.info("Game started from lobby {}", lobbyId);
    }

    /**
     * Retrieves a list of all players currently in the specified lobby.
     *
     * @param lobbyId The ID of the lobby.
     * @return A list of maps containing player information:
     *             userId
     *             username
     *             ready
     *             character
     */
    public List<Map<String, Object>> getLobbyPlayers(Long lobbyId) {
        return participantsRepo.findByLobbyId(lobbyId).stream()
                .map(p -> Map.<String, Object>of(
                        "userId", p.getUser().getId(),
                        "username", p.getUser().getUsername(),
                        "ready", p.isReady(),
                        "character", p.getCharacterDecal()
                ))
                .toList();
    }

    /**
     * Checks if all players in a lobby have marked themselves as ready.
     *
     * @param lobbyId The ID of the lobby.
     * @return True if all players are ready, false otherwise.
     */
    public boolean areAllPlayersReady(Long lobbyId) {
        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);
        return !players.isEmpty() && players.stream().allMatch(LobbyParticipants::isReady);
    }

    /**
     * Determines whether a lobby meets the requirements to start a game.
     * A valid game requires between 2 and 4 players.
     *
     * @param lobbyId The ID of the lobby.
     * @return True if the game can start, false otherwise.
     */
    public boolean canStartGame(Long lobbyId) {
        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);
        return players.size() >= 2 && players.size() <= 4;
    }

    /**
     * Retrieves the in-memory {@link LobbiesSession} object for a given lobby ID.
     * This is used for managing live lobby events and WebSocket communication.
     *
     * @param lobbyId The ID of the lobby.
     * @return The {@link LobbiesSession} associated with the given lobby ID, or null if none exists.
     */
    public LobbiesSession getLobby(Long lobbyId) {
        return activeLobbies.get(lobbyId);
    }
}
