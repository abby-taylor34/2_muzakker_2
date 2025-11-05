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
 * Service responsible for managing player participation within game sessions.
 *
 * The {@code GameParticipantsService} handles persistence, state tracking, and
 * status updates for all users participating in a specific {@link Game}.
 * It acts as the bridge between gameplay logic (e.g., deaths, kills, or leaving)
 * and the database layer, ensuring accurate synchronization of player states.
 *
 * Responsibilities:
 *   Registering players when they join a game
 *   Tracking kills, deaths, and disconnections
 *   Determining game termination conditions (e.g., all players dead)
 *   Fetching player stats and game participation data
 *
 * All modifying operations are transactional to maintain data integrity during
 * concurrent gameplay updates.
 **/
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
     * Registers a new player as a participant in the given game.
     *
     * Ensures that both the game and user exist and prevents duplicate joins.
     * Once added, the participant record is persisted and tracked throughout the session.
     *
     * @param gameId the unique identifier of the game
     * @param userId the unique identifier of the joining user
     * @return the persisted {@link GameParticipants} record
     * @throws RuntimeException if the game, user, or existing participation is invalid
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
     * Increments the kill count for a given player in a specific game.
     *
     * @param gameId the ID of the active game
     * @param userId the ID of the player who made the kill
     * @throws RuntimeException if the participant is not found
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
     * Marks a player as dead within the given game.
     *
     * Used when a player’s HP reaches zero or they otherwise die during a session.
     * This method increments their death count and flags them as inactive.
     *
     * @param gameId the ID of the active game
     * @param userId the ID of the player who has died
     * @throws RuntimeException if the participant record does not exist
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
     * Marks a player as having left the game early.
     *
     * This flag is used when players voluntarily disconnect or exit before
     * the game ends, allowing them to be tracked as spectators if they rejoin.
     *
     * @param gameId the ID of the active game
     * @param userId the ID of the player leaving the game
     * @throws RuntimeException if the participant record does not exist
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
     * Checks whether all participants in a given game are dead.
     *
     * @param gameId the ID of the active game
     * @return {@code true} if all players are marked as dead; otherwise {@code false}
     */
    public boolean areAllPlayersDead(Long gameId) {
        List<GameParticipants> participants = gameParticipantsRepo.findByGame_GameId(gameId);
        return participants.stream().allMatch(p -> !p.isAlive());
    }

    /**
     * Retrieves all participant records for a given game.
     *
     * Could be used for scoreboard generation or summary views at the end of a match.
     *
     * @param gameId the ID of the game
     * @return a list of {@link GameParticipants} objects representing all players in the game
     */
    public List<GameParticipants> getParticipantsForGame(Long gameId) {
        return gameParticipantsRepo.findByGame_GameId(gameId);
    }
}
