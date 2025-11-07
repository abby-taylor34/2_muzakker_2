package com.mimicry.Game;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
                    response.put("gameId", game.getGameId());
                    response.put("lobbyId",
                            game.getLobbyId() != null ? game.getLobbyId().getId() : null);
                    response.put("status", game.getStatus());
                    response.put("startTime", game.getStartTime());
                    response.put("endTime", game.getEndTime());
                    response.put("durationSeconds", game.getDurationSeconds());
                    response.put("stateData", game.getGameState());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

}
