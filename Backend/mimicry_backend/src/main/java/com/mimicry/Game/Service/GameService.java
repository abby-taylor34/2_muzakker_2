package com.mimicry.Game.Service;

import com.mimicry.Game.Domain.Game;
import com.mimicry.Game.Domain.GameStatus;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Author: Anna Hlusak
 *
 * This is the GameService class, which tracks abilities to start, end, terminate, or cancel the game.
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
     * Starts game with a time of 5 minutes.
     * @param gameId
     * @return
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
     * End of game / normal finish, where the winner is automatically determined
     * via highest score. See GameScoreEvents for more context.
     * @param gameId
     * @return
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
     * Early termination of the game, in which all players have died before
     * the conclusion of the round time. Essentially could be seen as a "defeat".
     * @param gameId
     * @return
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
     * Cancels the game, in which the lobby is dissolved before the start.
     * @param gameId
     * @return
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
