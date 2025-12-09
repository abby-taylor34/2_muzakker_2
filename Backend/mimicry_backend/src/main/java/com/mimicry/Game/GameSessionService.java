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

/**
 * Service class responsible for managing active game sessions,
 * including recording player actions, updating participant statistics,
 * and finalizing games when they conclude.
 *
 * This service interacts with {@link Game}, {@link com.mimicry.GameParticipants.GameParticipants},
 * and {@link Lobbies} to ensure all game data is consistently persisted.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GameSessionService {
    private final GameParticipantsRepository gameParticipantsRepo;
    private final GameRepository gameRepo;
    private final LobbiesRepository lobbiesRepo;
    private final UserRepository userRepo;

    /**
     * Records that a player has killed a monster during a game.
     * Updates the participant's monster kill count and awards XP.
     *
     * @param gameId   the ID of the game the player is in
     * @param userId   the ID of the player performing the action
     * @param targetId
     * @param xpGained the amount of XP earned for the kill
     */
    public void recordPlayerKill(Long gameId, Long userId, Long targetId, int xpGained) {
        gameParticipantsRepo.findByGameGameIdAndUserId(gameId, userId)
                .ifPresent(gp -> {
                    gp.incrementMonstersKilled();
                    gp.setFinalXp(gp.getFinalXp() + xpGained);
                    gameParticipantsRepo.save(gp);
                });
    }

    /**
     * Records that a player has opened a chest during a game.
     *
     * @param gameId     the ID of the game the player is in
     * @param userId     the ID of the player opening the chest
     * @param isMainChest whether the chest is the main chest of the game
     * @param xpGained    the amount of XP awarded for opening the chest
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
     * Finalizes a game session by:
     *   Setting the winning player and closing the game
     *   Saving the final XP, placement, and survival time for each participant
     *   Marking the associated lobby as completed
     *
     * This method is transactional to ensure all game-ending operations
     * are committed atomically.
     *
     * @param gameId        the ID of the game to finalize
     * @param rankedPlayers ordered list of players ranked by final performance (winner first)
     * @param totalTicks    total number of ticks the game lasted (10 ticks = 1 second)
     * @throws RuntimeException if the game cannot be found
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