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

@RestController
@RequestMapping("/api/game-participants")
@RequiredArgsConstructor
public class GameParticipantsController {
    private final GameParticipantsRepository repo;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;

    @GetMapping("/game/{gameId}")
    public List<GameParticipants> getGameParticipants(@PathVariable Long gameId) {
        return repo.findByGameGameId(gameId);
    }

    @GetMapping("/game/{gameId}/leaderboard")
    public List<GameParticipants> getGameLeaderboard(@PathVariable Long gameId) {
        return repo.findGameLeaderboard(gameId);
    }

    @GetMapping("/user/{userId}")
    public List<GameParticipants> getUserGameHistory(@PathVariable Long userId) {
        return repo.findRecentGamesByUser(userId);
    }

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

    @PostMapping("/{gameId}/join/{userId}")
    public ResponseEntity<GameParticipants> joinGame(@PathVariable Long gameId, @PathVariable Long userId) {
        // Check if already in game
        if (repo.existsByGameGameIdAndUserId(gameId, userId)) {
            return ResponseEntity.badRequest().build();
        }

        // Check if user is in any active game
        if (repo.isUserInActiveGame(userId)) {
            return ResponseEntity.badRequest().build();
        }

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        GameParticipants gp = new GameParticipants();

        return ResponseEntity.ok(repo.save(gp));
    }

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