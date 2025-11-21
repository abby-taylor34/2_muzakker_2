package com.mimicry.LobbyToGame;

import com.mimicry.Game.*;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.mimicry.Lobbies.Lobbies.LobbyStatus.IN_GAME;

/**
 * Author: Anna Hlusak
 * Date: 10/07/2025, Edits: 11/06/2025
 *
 * LobbyToGameService is responsible for transitioning a lobby into an active game session.
 * It retrieves the lobby and its participants, creates a new {@link Game} entity, registers it
 * in the {@link GameManager}, and broadcasts a "game_starting" event to all connected lobby players.
 *
 * This service acts as the main bridge between the lobby system and the live game WebSocket layer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LobbyToGameService {

    /**
     * Repository imports for the service functionality.
     */
    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository participantsRepo;
    private final GameRepository gameRepo;
    private LobbyWebSocketHandler lobbyWebSocketHandler;
    private final Map<Long, Lobbies> activeLobbies;
    private GameSessionService sessionService;
    private final GameParticipantsRepository gameParticipantsRepo;

    /**
     * Checks if all players in the given lobby are ready and if there are
     * enough participants to start the game. If so, transitions to a game.
     *
     * @param lobbyId the lobby ID to check readiness for
     */
    @Transactional
    public void checkAndStartGameIfReady(Long lobbyId) {
        Lobbies lobby = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        List<LobbyParticipants> lobbyPlayers = participantsRepo.findByLobbyId(lobbyId);

        // Must have at least 2 players
        if (lobbyPlayers.size() < 2) {
            log.info("Lobby {} doesn't have enough players ({} found)", lobbyId, lobbyPlayers.size());
            return;
        }

        // If any player is not ready, don't start yet
        boolean allReady = lobbyPlayers.stream().allMatch(LobbyParticipants::isReady);
        if (!allReady) {
            log.info("Not all players in lobby {} are ready.", lobbyId);
            return;
        }

        // Prevent duplicate starts
        if (IN_GAME.equals(lobby.getStatus())) {
            log.warn("Lobby {} already in-game.", lobbyId);
            return;
        }

        startGame(lobbyId);
    }

    /**
     * Starts a new game session for the given lobby.
     *
     * Steps performed:
     *     Validates that the lobby exists and has enough players.
     *     Creates and persists a new {@link Game} entity.
     *     Initializes a new {@link GameSession} in {@link GameManager}.
     *     Broadcasts a "game_starting" event to all connected players via WebSocket.
     *
     * @param lobbyId The unique ID of the lobby to start the game from.
     * @throws RuntimeException if the lobby does not exist or has fewer than 2 players.
     */
    @Transactional
    public void startGame(Long lobbyId) {
        Lobbies lobby = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));

        // Prevent duplicate game creation
        if (IN_GAME.equals(lobby.getStatus())) {
            log.warn("Lobby {} already in game state.", lobbyId);
            return;
        }

        // Retrieve participants
        List<LobbyParticipants> lobbyPlayers = participantsRepo.findByLobbyId(lobbyId);
        if (lobbyPlayers.isEmpty()) {
            throw new IllegalStateException("No participants found for lobby " + lobbyId);
        }

        // Ensure minimum 2 players
        if (lobbyPlayers.size() < 2) {
            throw new IllegalStateException("Not enough players to start the game. Found: " + lobbyPlayers.size());
        }

        // Create and start the game
        Game game = new Game(lobby);
        game.startGame(); // sets status to ACTIVE and assigns startTime
        game = gameRepo.save(game);

        // Move all lobby participants into GameParticipants
        for (LobbyParticipants lp : lobbyPlayers) {
            GameParticipants gp = new GameParticipants();
            gp.setGame(game);
            gp.setUser(lp.getUser());
            // gp.setDecal(lp.getCharacterDecal());
            gp.setFinalXp(0);
            gameParticipantsRepo.save(gp);
        }

        // Update lobby status
        lobby.setStatus(IN_GAME);
        lobbiesRepo.save(lobby);

        log.info("Game {} created from lobby {} with {} players.",
                game.getGameId(), lobby.getId(), lobbyPlayers.size());
    }
}