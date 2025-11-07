package com.mimicry.GameParticipants;

import com.mimicry.Game.Game;
import com.mimicry.Game.GameRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for managing and querying {@link GameParticipants} data.
 *
 * Provides endpoints for retrieving game participants, leaderboards,
 * user statistics, and for joining or leaving games.
 */
@RestController
@RequestMapping("/api/game-participants")
@RequiredArgsConstructor
public class GameParticipantsController {

    /** Repository for managing {@link GameParticipants} entities. */
    private final GameParticipantsRepository repo;

    /** Repository for accessing {@link Game} entities. */
    private final GameRepository gameRepository;

    /** Repository for accessing {@link User} entities. */
    private final UserRepository userRepository;

    // -------------------------------------------------------------------------
    // Query Endpoints
    // -------------------------------------------------------------------------

    /**
     * Retrieves all participants for a specific game.
     *
     * @param gameId the ID of the game to query
     * @return a list of {@link GameParticipants} representing all players in the given game
     */
    @GetMapping("/game/{gameId}")
    public List<GameParticipants> getGameParticipants(@PathVariable Long gameId) {
        return repo.findByGameGameId(gameId);
    }

    /**
     * Retrieves the leaderboard for a specific game.
     *
     * Typically returns participants ordered by final XP, placement, or other metrics.
     *
     * @param gameId the ID of the game
     * @return a sorted list of participants for leaderboard display
     */
    @GetMapping("/game/{gameId}/leaderboard")
    public List<GameParticipants> getGameLeaderboard(@PathVariable Long gameId) {
        return repo.findGameLeaderboard(gameId);
    }

    /**
     * Retrieves a user's game participation history.
     *
     * @param userId the ID of the user
     * @return a list of recent {@link GameParticipants} records for that user
     */
    @GetMapping("/user/{userId}")
    public List<GameParticipants> getUserGameHistory(@PathVariable Long userId) {
        return repo.findRecentGamesByUser(userId);
    }

    /**
     * Retrieves aggregated statistics for a user's gameplay performance.
     *
     * Returns cumulative totals of XP, monsters killed, and chests opened,
     * along with the total number of completed games.
     *
     * @param userId the ID of the user
     * @return a {@link ResponseEntity} containing a map of statistical values
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<Map<String, Object>> getUserStats(@PathVariable Long userId) {
        long completedGames = repo.countCompletedGamesByUser(userId);
        Long totalXp = repo.getTotalXpByUser(userId);
        Long totalMonstersKilled = repo.getTotalMonstersKilledByUser(userId);
        Long totalChestsOpened = repo.getTotalChestsOpenedByUser(userId);

        return ResponseEntity.ok(Map.of(
                "completedGames", completedGames,
                "totalXp", totalXp != null ? totalXp : 0,
                "totalMonstersKilled", totalMonstersKilled != null ? totalMonstersKilled : 0,
                "totalChestsOpened", totalChestsOpened != null ? totalChestsOpened : 0
        ));
    }

    // -------------------------------------------------------------------------
    // Mutation Endpoints
    // -------------------------------------------------------------------------

    /**
     * Allows a user to join a game if eligible.
     *     Rejects if the user is already in the target game.
     *     Rejects if the user is currently in another active game.
     *
     * @param gameId the ID of the game the user is joining
     * @param userId the ID of the user joining the game
     * @return a {@link ResponseEntity} containing the created {@link GameParticipants} record,
     *         or {@code 400 Bad Request} if the join conditions are not met
     */
    @PostMapping("/{gameId}/join/{userId}")
    public ResponseEntity<GameParticipants> joinGame(@PathVariable Long gameId, @PathVariable Long userId) {
        // Check if already in this game
        if (repo.existsByGameGameIdAndUserId(gameId, userId)) {
            return ResponseEntity.badRequest().build();
        }

        // Check if user is in another active game
        if (repo.isUserInActiveGame(userId)) {
            return ResponseEntity.badRequest().build();
        }

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        GameParticipants gp = new GameParticipants(game, user);

        return ResponseEntity.ok(repo.save(gp));
    }

    /**
     * Marks a user as having left a game voluntarily.
     * Updates the participant record to {@link GameParticipants.CompletionStatus#ABANDONED}.
     *
     * @param gameId the ID of the game being left
     * @param userId the ID of the user leaving the game
     * @return {@code 200 OK} if successfully marked as left,
     *         {@code 404 Not Found} if the participant record doesn’t exist
     */
    @PostMapping("/{gameId}/leave/{userId}")
    public ResponseEntity<Void> leaveGame(@PathVariable Long gameId, @PathVariable Long userId) {
        return repo.findByGameGameIdAndUserId(gameId, userId)
                .map(participant -> {
                    participant.markAsAbandoned();
                    repo.save(participant);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
