package com.mimicry.Game.Service;

import com.mimicry.Game.Model.Game;
import com.mimicry.Game.Model.GameParticipants;
import com.mimicry.Game.Repository.GameParticipantsRepository;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Author: Anna Hlusak
 *
 * (INSERT JAVADOC)
 */
@Service
public class GameParticipantsService {

    private final GameParticipantsRepository gameParticipantsRepo;
    private final GameRepository gameRepo;
    private final UserRepository userRepo;

    public GameParticipantsService(GameParticipantsRepository gameParticipantsRepo,
                                   GameRepository gameRepo,
                                   UserRepository userRepo) {
        this.gameParticipantsRepo = gameParticipantsRepo;
        this.gameRepo = gameRepo;
        this.userRepo = userRepo;
    }

    /**
     * A new player joins the game and is added to the repository tracking them.
     * @param gameId
     * @param userId
     * @return
     */
    @Transactional
    public GameParticipants joinGame(Long gameId, Long userId) {
        Game game = gameRepo.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Prevent duplicate join
        if (gameParticipantsRepo.existsByGame_GameIdAndUser_Id(gameId, userId)) {
            throw new RuntimeException("User already joined this game.");
        }

        GameParticipants participant = new GameParticipants(game, user);
        return gameParticipantsRepo.save(participant);
    }

    /**
     * Increment kills for a given user. Used by ScoringService internally.
     * @param gameId
     * @param userId
     */
    @Transactional
    public void addKill(Long gameId, Long userId) {
        GameParticipants participant = gameParticipantsRepo
                .findByGame_GameIdAndUser_Id(gameId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.setKills(participant.getKills() + 1);
        gameParticipantsRepo.save(participant);
    }

    /**
     * Mark the player as dead. Applied to game functions where the user dies, leaves early,
     * et cetera. Open to more development looking ahead.
     * @param gameId
     * @param userId
     */
    @Transactional
    public void markPlayerDead(Long gameId, Long userId) {
        GameParticipants participant = gameParticipantsRepo
                .findByGame_GameIdAndUser_Id(gameId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.setDeaths(participant.getDeaths() + 1);
        participant.setAlive(false);
        gameParticipantsRepo.save(participant);
    }

    /**
     * If a player leaves early, make them a spectator should they rejoin.
     * @param gameId
     * @param userId
     */
    @Transactional
    public void leaveGame(Long gameId, Long userId) {
        GameParticipants participant = gameParticipantsRepo
                .findByGame_GameIdAndUser_Id(gameId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.setAlive(false);
        participant.setLeftAt(LocalDateTime.now());
        gameParticipantsRepo.save(participant);
    }

    /**
     * Check if all players are dead, for a potential early termination if fulfilled as true
     * @param gameId
     * @return
     */
    public boolean areAllPlayersDead(Long gameId) {
        List<GameParticipants> participants = gameParticipantsRepo.findByGame_GameId(gameId);
        return participants.stream().allMatch(p -> !p.isAlive());
    }

    /**
     * For scoreboard, fetch participants and their respective scores for the round. Open
     * to frontend (Cole and Corbyn) whether or not they'd like to implement this in the future!
     * @param gameId
     * @return
     */
    public List<GameParticipants> getParticipantsForGame(Long gameId) {
        return gameParticipantsRepo.findByGame_GameId(gameId);
    }
}
