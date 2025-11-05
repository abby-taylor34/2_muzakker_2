package com.mimicry.Game.Service;

import com.mimicry.Game.Model.Game;
import com.mimicry.Game.Domain.Enums.GameStatus;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.Game.Model.GameParticipants;
import com.mimicry.Game.Repository.GameParticipantsRepository;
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
 * Author: Anna Hlusak
 */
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
     * @throws RuntimeException if the game does not exist or is not in a PENDING state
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

        return gameRepo.save(game);
    }

    /**
     * Ends the game normally and determines the winner based on the highest score.
     * Records the end time, calculates total duration, and marks the game as COMPLETED.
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

        List<GameParticipants> participants =
                participantsRepo.findByGame_GameId(gameId);

        // pick highest score as winner
        GameParticipants winner = participants.stream()
                .max(Comparator.comparingInt(GameParticipants::getScore))
                .orElse(null);

        if (winner != null) {
            game.setWinner(winner.getUser());
        }

        game.setEndTime(LocalDateTime.now());
        game.setDurationSeconds(
                (int) Duration.between(game.getStartTime(), game.getEndTime()).getSeconds()
        );
        game.setStatus(GameStatus.COMPLETED);

        return gameRepo.save(game);
    }

    /**
     * Terminates the game early, marking it as a defeat or forced end.
     * Typically used when all players have been eliminated before the round concludes.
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

        return gameRepo.save(game);
    }

    /**
     * Cancels the game before it begins, dissolving the lobby and removing it
     * from the active game pool. Only applicable to games that have not yet started.
     *
     * @param gameId the ID of the game to cancel
     * @return the updated {@link Game} entity
     * @throws RuntimeException if the game does not exist or is already running or completed
     */
    @Transactional
    public Game cancelGame(Long gameId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found."));

        if (game.getStatus() != GameStatus.PENDING) {
            throw new RuntimeException("Cannot cancel game: already running or finished.");
        }

        game.setStatus(GameStatus.CANCELLED);
        return gameRepo.save(game);
    }
}
