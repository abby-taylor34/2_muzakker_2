package com.mimicry.GameParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link GameParticipants} entities.
 *
 * Provides methods for accessing participant data across games, including
 * leaderboards, user statistics, active participation, and historical records.
 * Custom JPQL queries are used to handle aggregate and ordered lookups.
 *
 * Common usage examples:
 * List<GameParticipants> participants = repo.findByGameGameId(5L);
 * boolean inGame = repo.isUserInActiveGame(userId);
 * long completed = repo.countCompletedGamesByUser(userId);
 */
@Repository
public interface GameParticipantsRepository extends JpaRepository<GameParticipants, Long> {

    // -------------------------------------------------------------------------
    // Basic Queries
    // -------------------------------------------------------------------------

    /**
     * Finds all participants for a specific game.
     *
     * @param gameId the ID of the game
     * @return a list of {@link GameParticipants}
     */
    List<GameParticipants> findByGameGameId(Long gameId);

    /**
     * Finds all participation records for a specific user across all games.
     *
     * @param userId the user's ID
     * @return a list of {@link GameParticipants}
     */
    List<GameParticipants> findByUserId(Long userId);

    /**
     * Finds a participant record for a specific user within a specific game.
     *
     * @param gameId the game ID
     * @param userId the user ID
     * @return an {@link Optional} containing the participant record if found
     */
    Optional<GameParticipants> findByGameGameIdAndUserId(Long gameId, Long userId);

    // -------------------------------------------------------------------------
    // Counting Queries
    // -------------------------------------------------------------------------

    /**
     * Counts how many players are in a given game.
     *
     * @param gameId the game ID
     * @return the number of participants in that game
     */
    long countByGameGameId(Long gameId);

    /**
     * Counts how many players in a given game have a specific completion status.
     *
     * @param gameId  the game ID
     * @param status  the {@link GameParticipants.CompletionStatus}
     * @return the count of matching participants
     */
    long countByGameGameIdAndCompletionStatus(Long gameId, GameParticipants.CompletionStatus status);

    // -------------------------------------------------------------------------
    // Existence Checks
    // -------------------------------------------------------------------------

    /**
     * Checks whether a user is already participating in a specific game.
     *
     * @param gameId the game ID
     * @param userId the user ID
     * @return {@code true} if the user is already in the game
     */
    boolean existsByGameGameIdAndUserId(Long gameId, Long userId);

    // -------------------------------------------------------------------------
    // Status-Based Queries
    // -------------------------------------------------------------------------

    /**
     * Finds participants in a game filtered by their completion status.
     *
     * @param gameId the game ID
     * @param status the desired {@link GameParticipants.CompletionStatus}
     * @return a list of participants with that status
     */
    List<GameParticipants> findByGameGameIdAndCompletionStatus(Long gameId, GameParticipants.CompletionStatus status);

    /**
     * Finds players who completed a game, ordered by XP descending (leaderboard style).
     *
     * @param gameId the game ID
     * @param status must typically be {@link GameParticipants.CompletionStatus#COMPLETED}
     * @return ordered list of participants
     */
    List<GameParticipants> findByGameGameIdAndCompletionStatusOrderByFinalXpDesc(Long gameId, GameParticipants.CompletionStatus status);

    // -------------------------------------------------------------------------
    // Aggregate Statistics
    // -------------------------------------------------------------------------

    /**
     * Counts how many games a user has completed.
     */
    @Query("SELECT COUNT(gp) FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'COMPLETED'")
    long countCompletedGamesByUser(@Param("userId") Long userId);

    /**
     * Calculates the total XP a user has earned across completed games.
     */
    @Query("SELECT SUM(gp.finalXp) FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'COMPLETED'")
    Long getTotalXpByUser(@Param("userId") Long userId);

    /**
     * Calculates the total number of monsters killed by a user.
     */
    @Query("SELECT SUM(gp.monstersKilled) FROM GameParticipants gp WHERE gp.user.id = :userId")
    Long getTotalMonstersKilledByUser(@Param("userId") Long userId);

    /**
     * Calculates the total number of chests opened by a user.
     */
    @Query("SELECT SUM(gp.chestsOpened) FROM GameParticipants gp WHERE gp.user.id = :userId")
    Long getTotalChestsOpenedByUser(@Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Leaderboard Queries
    // -------------------------------------------------------------------------

    /**
     * Finds all completed participants across all games, ordered by XP (global leaderboard).
     */
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.completionStatus = 'COMPLETED' ORDER BY gp.finalXp DESC")
    List<GameParticipants> findTopPlayers();

    /**
     * Retrieves a leaderboard for a single game, sorted by final XP.
     */
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.game.gameId = :gameId ORDER BY gp.finalXp DESC")
    List<GameParticipants> findGameLeaderboard(@Param("gameId") Long gameId);

    // -------------------------------------------------------------------------
    // User History Queries
    // -------------------------------------------------------------------------

    /**
     * Retrieves a user's most recent games, ordered by join time.
     */
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.user.id = :userId ORDER BY gp.joinedAt DESC")
    List<GameParticipants> findRecentGamesByUser(@Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Active Participation Queries
    // -------------------------------------------------------------------------

    /**
     * Finds all currently active players (status = PLAYING) in a given game.
     */
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.game.gameId = :gameId AND gp.completionStatus = 'PLAYING'")
    List<GameParticipants> findActivePlayersInGame(@Param("gameId") Long gameId);

    /**
     * Checks if a user is currently in any active game (status = PLAYING).
     *
     * @param userId the user's ID
     * @return {@code true} if the user is currently in an active game
     */
    @Query("SELECT COUNT(gp) > 0 FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'PLAYING'")
    boolean isUserInActiveGame(@Param("userId") Long userId);
}
