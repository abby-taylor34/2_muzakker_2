package com.mimicry.GameParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GameParticipantsRepository extends JpaRepository<GameParticipants, Long> {

    // Basic queries
    List<GameParticipants> findByGameGameId(Long gameId);
    List<GameParticipants> findByUserId(Long userId);
    Optional<GameParticipants> findByGameGameIdAndUserId(Long gameId, Long userId);

    // Count queries
    long countByGameGameId(Long gameId);
    long countByGameGameIdAndCompletionStatus(Long gameId, GameParticipants.CompletionStatus status);

    // Existence checks
    boolean existsByGameGameIdAndUserId(Long gameId, Long userId);

    // Find by completion status
    List<GameParticipants> findByGameGameIdAndCompletionStatus(Long gameId, GameParticipants.CompletionStatus status);

    // Find players who completed the game (for scoring)
    List<GameParticipants> findByGameGameIdAndCompletionStatusOrderByFinalXpDesc(Long gameId, GameParticipants.CompletionStatus status);

    // Statistics queries
    @Query("SELECT COUNT(gp) FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'COMPLETED'")
    long countCompletedGamesByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(gp.finalXp) FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'COMPLETED'")
    Long getTotalXpByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(gp.monstersKilled) FROM GameParticipants gp WHERE gp.user.id = :userId")
    Long getTotalMonstersKilledByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(gp.chestsOpened) FROM GameParticipants gp WHERE gp.user.id = :userId")
    Long getTotalChestsOpenedByUser(@Param("userId") Long userId);

    // Leaderboard queries
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.completionStatus = 'COMPLETED' ORDER BY gp.finalXp DESC")
    List<GameParticipants> findTopPlayers();

    @Query("SELECT gp FROM GameParticipants gp WHERE gp.game.gameId = :gameId ORDER BY gp.finalXp DESC")
    List<GameParticipants> findGameLeaderboard(@Param("gameId") Long gameId);

    // Recent games for a user
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.user.id = :userId ORDER BY gp.joinedAt DESC")
    List<GameParticipants> findRecentGamesByUser(@Param("userId") Long userId);

    // Find active players in a game
    @Query("SELECT gp FROM GameParticipants gp WHERE gp.game.gameId = :gameId AND gp.completionStatus = 'PLAYING'")
    List<GameParticipants> findActivePlayersInGame(@Param("gameId") Long gameId);

    // Check if user is in any active game
    @Query("SELECT COUNT(gp) > 0 FROM GameParticipants gp WHERE gp.user.id = :userId AND gp.completionStatus = 'PLAYING'") // ✅ FIXED
    boolean isUserInActiveGame(@Param("userId") Long userId);
}
