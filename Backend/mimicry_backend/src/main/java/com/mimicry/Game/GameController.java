package com.mimicry.Game;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller responsible for managing game creation, initialization,
 * and real-time state retrieval.
 *
 * This controller acts as the main entry point for game-related
 * HTTP API operations, including starting new games and fetching
 * the current state of active games.
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    /** Repository for managing {@link Game} persistence. */
    private final GameRepository gameRepo;

    /** Repository for accessing participants within a lobby. */
    private final LobbyParticipantsRepository lobbyParticipantsRepo;

    /** Repository for accessing and updating lobby data. */
    private final LobbiesRepository lobbiesRepo;

    /** Manages the creation and lifecycle of game sessions. */
    private final GameManager gameManager;

    /**
     * Starts a new game associated with the given lobby.
     *
     * This endpoint creates a {@link Game} entity, initializes a
     * {@link GameSession} using the {@link GameManager}, starts the session,
     * and updates the associated lobby’s status.
     *
     * Typical request path:
     * POST /api/games/start/{lobbyId}
     *
     * @param lobbyId the ID of the lobby from which the game should start
     * @return a {@link ResponseEntity} containing the new game's ID
     *         and the number of participating players
     * @throws RuntimeException if the lobby with the given ID does not exist
     */
    @PostMapping("/start/{lobbyId}")
    public ResponseEntity<Map<String, Object>> startGame(@PathVariable Long lobbyId) {
        Lobbies lobby = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        // Create and save the new game
        Game game = new Game(lobby);
        game = gameRepo.save(game);

        // Fetch all participants in the lobby
        List<LobbyParticipants> players = lobbyParticipantsRepo.findByLobbyId(lobbyId);

        // Create and start a game session
        GameSession gameSession = gameManager.createGame(game, players);
        gameSession.startGame();

        // Update lobby state
        lobby.startGame();
        lobbiesRepo.save(lobby);

        return ResponseEntity.ok(Map.of(
                "gameId", game.getGameId(),
                "players", players.size()
        ));
    }

    /**
     * Retrieves the current state of an active game session.
     *
     * This endpoint allows clients (typically the frontend)
     * to poll or fetch real-time information about the game’s
     * progress, including its phase, active players, and tick count.
     *
     * Typical request path
     * GET /api/games/{gameId}/state
     *
     * @param gameId the ID of the game session to fetch
     * @return a {@link ResponseEntity} containing a map of game state attributes,
     *         or a 404 response if the game does not exist
     */
    @GetMapping("/{gameId}/state")
    public ResponseEntity<Map<String, Object>> getGameState(@PathVariable Long gameId) {
        GameSession game = GameManager.getGame(gameId);
        if (game == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(Map.of(
                "gameId", gameId,
                "phase", game.getPhase(),
                "players", game.getPlayers().size(),
                "tick", game.getTickCount()
        ));
    }
}
