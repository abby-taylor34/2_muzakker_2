package com.mimicry.Game;

import com.mimicry.GameParticipants.GameParticipantsRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameSessionService {
    private final GameParticipantsRepository gameParticipantsRepo;
    private final GameRepository gameRepo;
    private final LobbiesRepository lobbiesRepo;
    private final UserRepository userRepo;

    /**
     * Records that a player killed a monster.
     */
    public void recordMonsterKill(Long gameId, Long userId, int xpGained) {
        gameParticipantsRepo.findByGameGameIdAndUserId(gameId, userId)
                .ifPresent(gp -> {
                    gp.incrementMonstersKilled();
                    gp.setFinalXp(gp.getFinalXp() + xpGained);
                    gameParticipantsRepo.save(gp);
                });
    }

    /**
     * Records that a player opened a chest
     */
    public void recordChestOpen(Long gameId, Long userId, boolean isMainChest, int xpGained) {
        gameParticipantsRepo.findByGameGameIdAndUserId(gameId, userId)
                .ifPresent(gp -> {
                    gp.incrementChestsOpened(isMainChest);
                    gp.setFinalXp(gp.getFinalXp() + xpGained);
                    gameParticipantsRepo.save(gp);
                });
    }

    /**
     * Finalizes game and updates all participant records
     */
    @Transactional
    public void finalizeGame(Long gameId, List<GameSession.Player> rankedPlayers, int totalTicks) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        // Update game entity
        if (!rankedPlayers.isEmpty()) {
            User winner = userRepo.findById(rankedPlayers.get(0).getId())
                    .orElse(null);
            game.endGame(winner);
        } else {
            game.setStatus(Game.GameStatus.COMPLETED);
            game.setEndTime(LocalDateTime.now());
        }
        gameRepo.save(game);

        // Update all participant records with final stats
        for (int i = 0; i < rankedPlayers.size(); i++) {
            GameSession.Player p = rankedPlayers.get(i);
            int position = i + 1;
            int survivalSeconds = totalTicks / 10; // 10 ticks per second

            gameParticipantsRepo.findByGameGameIdAndUserId(gameId, p.getId())
                    .ifPresent(gp -> {
                        gp.completeGame(p.getXp(), position, survivalSeconds);
                        gameParticipantsRepo.save(gp);
                        log.info("Player {} finished position {} with {} XP",
                                p.getUsername(), position, p.getXp());
                    });
        }

        // Update lobby status
        Lobbies lobby = game.getLobbyId();
        lobby.completeGame();
        lobbiesRepo.save(lobby);

        log.info("Game {} finalized with {} players", gameId, rankedPlayers.size());
    }
}