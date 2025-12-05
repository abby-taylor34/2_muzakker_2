package com.mimicry.Game;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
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

    private final GameRepository gameRepo;

    /**
     * Retrieves a list of all games stored in the database.
     *
     * Example request:
     * GET /api/games
     *
     * @return a {@link ResponseEntity} containing a list of all {@link Game} entities.
     *         Returns HTTP 200 with an empty list if no games exist.
     */
    @GetMapping
    public ResponseEntity<List<GameResponse>> getAllGames() {
        List<GameResponse> responses = gameRepo.findAll()
                .stream()
                .map(GameResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Retrieves all games that match a given status value.
     *
     * Example request:
     * GET /api/games/status/ACTIVE
     * GET /api/games/status/WAITING
     * GET /api/games/status/ENDED
     *
     * @param status the desired game status (e.g., "ACTIVE", "INACTIVE", "WAITING")
     * @return a {@link ResponseEntity} containing all games with that status.
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getGamesByStatus(@PathVariable String status) {
        try {
            Game.GameStatus enumStatus = Game.GameStatus.valueOf(status.toUpperCase());

            List<GameResponse> responses = gameRepo.findByStatus(enumStatus)
                    .stream()
                    .map(GameResponse::fromEntity)
                    .toList();

            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + status);
        }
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
    public ResponseEntity<?> getGameState(@PathVariable Long gameId) {
        return gameRepo.findById(gameId)
                .map(game -> {
                    Map<String, Object> response = new HashMap<>();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                    // Compute live duration if game is active
                    Long duration = null;
                    if (game.getEndTime() != null) {
                        duration = game.getDurationSeconds() != null
                                ? game.getDurationSeconds().longValue() : 0L;
                    } else if (game.getStartTime() != null) {
                        duration = Duration.between(
                                game.getStartTime(), LocalDateTime.now()).getSeconds();
                    }

                    response.put("gameId", game.getGameId());
                    response.put("lobbyId",
                            game.getLobbyId() != null ? game.getLobbyId().getId() : null);
                    response.put("status", game.getStatus());
                    response.put("startTime",
                            game.getStartTime() != null
                                    ? game.getStartTime().format(formatter)
                                    : null);
                    response.put("endTime",
                            game.getEndTime() != null
                                    ? game.getEndTime().format(formatter)
                                    : null);
                    response.put("durationSeconds", duration);
                    response.put("stateData", game.getGameState());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}