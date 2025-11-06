package com.mimicry.Game.Service;

import com.mimicry.Game.Model.Game;
import com.mimicry.Game.Model.GameParticipants;
import com.mimicry.Game.Repository.GameParticipantsRepository;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service responsible for managing player participation within game sessions.
 *
 * This service handles persistence, state tracking, and status updates for all
 * users participating in a specific {@link Game}. It acts as the bridge between
 * gameplay logic and the database layer.
 *
 * Responsibilities:
 * - Registering players when they join a game
 * - Tracking XP gains, kills, deaths, and disconnections
 * - Marking special achievements (e.g., main chest finder)
 * - Determining game termination conditions (e.g., all players dead)
 * - Fetching player stats and game participation data
 *
 * All modifying operations are transactional to maintain data integrity during
 * concurrent gameplay updates.
 *
 * Author: Anna Hlusak
 */
@Slf4j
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
        GameParticipants saved = gameParticipantsRepo.save(participant);
        log.info("Player {} joined game {}", userId, gameId);
        return saved;
    }

    /**
     * Awards experience points to a player.
     *
     * This method syncs in-memory XP with the database immediately,
     * ensuring important events (chest opens, monster kills) are persisted
     * right away rather than waiting for periodic checkpoint saves.
     *
     * @param gameId the ID of the active game
     * @param userId the ID of the player receiving XP
     * @param xpAmount the amount of XP to add
     * @throws RuntimeException if the participant record does not exist
     */
    @Transactional
    public void addExperience(Long gameId, Long userId, int xpAmount) {
        GameParticipants participant = gameParticipantsRepo
                .findByGame_GameIdAndUser_Id(gameId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.addExperience(xpAmount); // Uses existing method in entity
        gameParticipantsRepo.save(participant);

        log.debug("Added {} XP to player {} in game {} (total: {})",
                xpAmount, userId, gameId, participant.getExperienceGained());
    }

    /**
     * Marks that a player found the main chest.
     *
     * This flag is used for determining winners in tiebreaker scenarios.
     * If two players have the same XP, the one who found the main chest wins.
     *
     * @param gameId the ID of the active game
     * @param userId the ID of the player who found the main chest
     * @throws RuntimeException if the participant record does not exist
     */
    @Transactional
    public void markMainChestFound(Long gameId, Long userId) {
        GameParticipants participant = gameParticipantsRepo
                .findByGame_GameIdAndUser_Id(gameId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.setHasMainChest(true);
        gameParticipantsRepo.save(participant);

        log.info("Marked main chest found for player {} in game {}", userId, gameId);
    }

    /**
     * Increments the kill count for a given player in a specific game.
     *
     * Note: In PvE mode, this is currently unused since players don't kill each other.
     * Kept for potential future game modes or achievements.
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

        log.info("Player {} kill count incremented in game {}", userId, gameId);
    }

    /**
     * Marks a player as dead within the given game.
     *
     * Used when a player's HP reaches zero. In PvE mode, this would typically
     * happen from environmental hazards or future monster attacks.
     *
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

        log.info("Player {} marked as dead in game {}", userId, gameId);
    }

    /**
     * Marks a player as having left the game early.
     *
     * This flag is used when players voluntarily disconnect or exit before
     * the game ends. They can still reconnect within 30 seconds.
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

        log.info("Player {} left game {}", userId, gameId);
    }

    /**
     * Checks whether all participants in a given game are dead.
     *
     * Used to determine if the game should be terminated early.
     * In PvE mode, this would trigger if all players die to monsters.
     *
     * @param gameId the ID of the active game
     * @return {@code true} if all players are marked as dead; otherwise {@code false}
     */
    public boolean areAllPlayersDead(Long gameId) {
        List<GameParticipants> participants = gameParticipantsRepo.findByGame_GameId(gameId);
        boolean allDead = participants.stream().allMatch(p -> !p.isAlive());

        if (allDead) {
            log.warn("All players dead in game {}", gameId);
        }

        return allDead;
    }

    /**
     * Retrieves all participant records for a given game.
     *
     * Used for scoreboard generation, winner determination, and summary views
     * at the end of a match.
     *
     * @param gameId the ID of the game
     * @return a list of {@link GameParticipants} objects representing all players
     */
    public List<GameParticipants> getParticipantsForGame(Long gameId) {
        return gameParticipantsRepo.findByGame_GameId(gameId);
    }
}