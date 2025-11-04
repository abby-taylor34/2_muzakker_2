package com.mimicry.UserStats;

import com.mimicry.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserStatsRepository extends JpaRepository<UserStats, Long> {

    /** ---------- BASIC CRUD OPERATIONS ------------ **/
    Optional<UserStats> findByUserId(Long userId);
    boolean existsByUserId(Long userId);

    default UserStats findByUserIdOrCreate(Long userId, User user) {
        return findByUserId(userId).orElse(new UserStats(user));
    }

    /** ---------------- STATISTICAL QUERIES -------------- **/

    @Query("SELECT us FROM UserStats us WHERE us.totalGamesPlayed >= :minGames ORDER BY us.winRate DESC")
    List<UserStats> findTopPlayersByWinRate(@Param("minGames") int minGames);

    @Query("SELECT us FROM UserStats us WHERE us.totalGamesPlayed >= :minGames ORDER BY us.killDeathRatio DESC")
    List<UserStats> findTopPlayersByKDR(@Param("minGames") int minGames);

    @Query("SELECT us FROM UserStats us WHERE us.totalGamesPlayed >= :minGames ORDER BY us.totalExperience DESC")
    List<UserStats> findTopPlayersByTotalExperience(@Param("minGames") int minGames);

    @Query("SELECT us FROM UserStats us WHERE us.totalGamesPlayed >= :minGames ORDER BY us.averageScorePerGame DESC")
    List<UserStats> findTopPlayersByAverageScore(@Param("minGames") int minGames);

    /** ---------------- LEADERBOARD QUERIES ---------------- **/

    @Query("SELECT us FROM UserStats us WHERE us.playerLevel >= :minLevel ORDER BY us.playerLevel DESC, us.totalExperience DESC")
    List<UserStats> findLeaderboardByLevel(@Param("minLevel") int minLevel);

    @Query("SELECT us FROM UserStats us ORDER BY us.totalCoinsEarned DESC")
    List<UserStats> findLeaderboardByTotalCoins();

    @Query("SELECT us FROM UserStats us ORDER BY us.longestKillStreak DESC")
    List<UserStats> findLeaderboardByKillStreak();

    @Query("SELECT us FROM UserStats us WHERE us.totalGamesWon >= 1 ORDER BY us.fastestVictorySeconds ASC")
    List<UserStats> findLeaderboardByFastestVictory();

    /** ---------------- ANALYTICS QUERIES ---------------------- **/

    @Query("SELECT COUNT(us) FROM UserStats us WHERE us.playerLevel >= :level")
    Long countPlayersAboveLevel(@Param("level") int level);

    @Query("SELECT AVG(us.winRate) FROM UserStats us WHERE us.totalGamesPlayed >= :minGames")
    Double getAverageWinRate(@Param("minGames") int minGames);

    @Query("SELECT AVG(us.killDeathRatio) FROM UserStats us WHERE us.totalGamesPlayed >= :minGames")
    Double getAverageKillDeathRatio(@Param("minGames") int minGames);

    @Query("SELECT AVG(us.playerLevel) FROM UserStats us")
    Double getAveragePlayerLevel();

    @Query("SELECT SUM(us.totalGamesPlayed) FROM UserStats us")
    Long getTotalGamesPlayedAcrossAllUsers();

    /** ---------------- ACHIEVEMENT QUERIES ---------------------- **/

    @Query("SELECT us FROM UserStats us WHERE us.perfectGames > 0 ORDER BY us.perfectGames DESC")
    List<UserStats> findPlayersWithPerfectGames();

    @Query("SELECT us FROM UserStats us WHERE us.mainChestsFound > 0 ORDER BY us.mainChestsFound DESC")
    List<UserStats> findPlayersWithMainChestFinds();

    @Query("SELECT us FROM UserStats us WHERE us.highestSingleGameScore >= :minScore ORDER BY us.highestSingleGameScore DESC")
    List<UserStats> findPlayersWithHighScores(@Param("minScore") int minScore);

    /** ---------------- ACTIVITY QUERIES ---------------------- **/

    @Query("SELECT us FROM UserStats us WHERE us.lastGamePlayed >= :sinceDate ORDER BY us.lastGamePlayed DESC")
    List<UserStats> findRecentlyActivePlayers(@Param("sinceDate") java.time.LocalDateTime sinceDate);

    @Query("SELECT us FROM UserStats us WHERE us.totalPlayTimeSeconds >= :minPlayTimeSeconds ORDER BY us.totalPlayTimeSeconds DESC")
    List<UserStats> findMostDedicatedPlayers(@Param("minPlayTimeSeconds") int minPlayTimeSeconds);

    /** ---------------- BATCH OPERATIONS ---------------------- **/

    @Query("UPDATE UserStats us SET us.currentCoins = us.currentCoins + :bonus WHERE us.playerLevel >= :minLevel")
    int addBonusCoinsToHighLevelPlayers(@Param("minLevel") int minLevel, @Param("bonus") int bonus);

    @Query("SELECT us FROM UserStats us WHERE us.currentCoins < :minCoins")
    List<UserStats> findPlayersWithLowCoins(@Param("minCoins") int minCoins);
}