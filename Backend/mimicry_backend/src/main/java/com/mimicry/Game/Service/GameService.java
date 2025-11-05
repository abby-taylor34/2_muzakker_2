package com.mimicry.Game.Service;

import com.mimicry.Game.Model.Game;
import com.mimicry.Game.Domain.Enums.GameStatus;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.Game.Model.GameParticipants;
import com.mimicry.Game.Repository.GameParticipantsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Handles the core lifecycle of a game, including start, completion, termination,
 * and cancellation. This service ensures proper state transitions and game timing,
 * and determines results such as the winner when applicable.
 *
 * Key Features:
 * - Manages game status transitions (PENDING → ACTIVE → COMPLETED)
 * - Calculates winner based on XP with sophisticated tiebreakers
 * - Assigns placement rankings (1st, 2nd, 3rd, 4th)
 * - Handles early termination scenarios
 * - Records game duration and timestamps
 *
 * Author: Anna Hlusak
 */
@Slf4j
@Service
public class GameService {

    private final GameRepository gameRepo;
    private final GameParticipantsRepository participantsRepo;

    public GameService(GameRepository gameRepo,
                       GameParticipantsRepository participantsRepo) {
        this.gameRepo = gameRepo;
        this.participantsRepo = participantsRepo;
    }

    /**
     * Starts the specified game and marks its status as ACTIVE.
     * The game start time is recorded and runtime tracking begins.
     *
     * @param gameId the ID of the game to start
     * @return the updated {@link Game} entity
     * @throws RuntimeException if the game does not exist or is not in PENDING state
     */
    @Transactional
    public Game startGame(Long gameId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        if (game.getStatus() != GameStatus.PENDING) {
            throw new RuntimeException("Cannot start game: invalid status");
        }

        game.setStartTime(LocalDateTime.now());
        game.setStatus(GameStatus.ACTIVE);

        Game saved = gameRepo.save(game);
        log.info("Game {} started at {}", gameId, game.getStartTime());
        return saved;
    }

    /**
     * Ends the game normally and determines the winner based on XP earned.
     *
     * Winner Determination Algorithm:
     * 1. Primary: Highest XP (from monsters and chests)
     * 2. Tiebreaker 1: Found main chest
     * 3. Tiebreaker 2: Fewest deaths
     * 4. Tiebreaker 3: Most kills (if applicable)
     *
     * Also assigns placement rankings (1st, 2nd, 3rd, 4th) to all participants.
     *
     * @param gameId the ID of the game to end
     * @return the updated {@link Game} entity with winner information
     * @throws RuntimeException if the game does not exist or is not currently active
     */
    @Transactional
    public Game endGame(Long gameId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found."));

        if (game.getStatus() != GameStatus.ACTIVE) {
            throw new RuntimeException("Cannot end game: not active.");
        }

        List<GameParticipants> participants = participantsRepo.findByGame_GameId(gameId);

        // Rank players with sophisticated tiebreaker logic
        List<GameParticipants> ranked = participants.stream()
                .sorted(Comparator
                        .comparingInt(GameParticipants::getExperienceGained).reversed() // Primary: XP
                        .thenComparing(p -> p.isHasMainChest() ? 0 : 1) // Tiebreaker 1: main chest (0 = has it = better)
                        .thenComparingInt(GameParticipants::getDeaths) // Tiebreaker 2: fewer deaths is better
                        .thenComparingInt(GameParticipants::getKills).reversed() // Tiebreaker 3: more kills is better
                )
                .toList();

        // Assign placements (1st, 2nd, 3rd, 4th)
        for (int i = 0; i < ranked.size(); i++) {
            GameParticipants participant = ranked.get(i);
            participant.setPlacement(i + 1);
            participantsRepo.save(participant);

            log.info("Game {} - Placement #{}: Player {} with {} XP{}",
                    gameId,
                    i + 1,
                    participant.getUser().getUsername(),
                    participant.getExperienceGained(),
                    participant.isHasMainChest() ? " (main chest)" : "");
        }

        // Set winner (1st place)
        if (!ranked.isEmpty()) {
            GameParticipants winner = ranked.get(0);
            game.setWinner(winner.getUser());
            log.info("Game {} winner: {} with {} XP",
                    gameId,
                    winner.getUser().getUsername(),
                    winner.getExperienceGained());
        }

        // Record end time and duration
        game.setEndTime(LocalDateTime.now());
        game.setDurationSeconds(
                (int) Duration.between(game.getStartTime(), game.getEndTime()).getSeconds()
        );
        game.setStatus(GameStatus.COMPLETED);

        Game saved = gameRepo.save(game);
        log.info("Game {} completed. Duration: {} seconds", gameId, game.getDurationSeconds());
        return saved;
    }

    /**
     * Terminates the game early, marking it as a forced end.
     *
     * Typically used when all players have been eliminated before the round concludes,
     * or when a critical error occurs that prevents normal game completion.
     *
     * @param gameId the ID of the game to terminate
     * @return the updated {@link Game} entity
     * @throws RuntimeException if the game does not exist or is not currently active
     */
    @Transactional
    public Game terminateGame(Long gameId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found."));

        if (game.getStatus() != GameStatus.ACTIVE) {
            throw new RuntimeException("Cannot terminate game: not active.");
        }

        game.setEndTime(LocalDateTime.now());
        game.setDurationSeconds(
                (int) Duration.between(game.getStartTime(), game.getEndTime()).getSeconds()
        );
        game.setStatus(GameStatus.TERMINATED);

        Game saved = gameRepo.save(game);
        log.warn("Game {} terminated early after {} seconds", gameId, game.getDurationSeconds());
        return saved;
    }

    /**
     * Cancels the game before it begins, dissolving the lobby and removing it
     * from the active game pool.
     *
     * Only applicable to games that have not yet started (PENDING status).
     *
     * @param gameId the ID of the game to cancel
     * @return the updated {@link Game} entity
     * @throws RuntimeException if the game does not exist or is already running/completed
     */
    @Transactional
    public Game cancelGame(Long gameId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found."));

        if (game.getStatus() != GameStatus.PENDING) {
            throw new RuntimeException("Cannot cancel game: already running or finished.");
        }

        game.setStatus(GameStatus.CANCELLED);

        Game saved = gameRepo.save(game);
        log.info("Game {} cancelled", gameId);
        return saved;
    }
}