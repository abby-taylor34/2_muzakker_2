package com.mimicry.UserStats;

import com.mimicry.User.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Represents the lifetime and current statistics of a user within the game.
 * Tracks detailed information including kills, deaths, assists, coins, experience,
 * level, playtime, achievements, and performance metrics such as win rate and K/D ratio.
 *
 * Provides methods to update statistics after a game, track purchases, calculate progression,
 * and compute derived metrics like average kills per game or experience progress to the next level.
 *
 * SOME OF THESE ARE EXPERIMENTAL AND NOT SET IN STONE, BUT I WANTED TO PROVIDE ADDITIONAL OPTIONS! ... I cannot sleep. It is 4am.
 */
@Entity
@Table(name = "user_stats")
public class UserStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** -------------- LIFETIME STATISTICS ------------ **/
    @Column(name = "total_games_played", nullable = false)
    private int totalGamesPlayed = 0;

    @Column(name = "total_games_won", nullable = false)
    private int totalGamesWon = 0;

    @Column(name = "total_kills", nullable = false)
    private int totalKills = 0;

    @Column(name = "total_deaths", nullable = false)
    private int totalDeaths = 0;

    @Column(name = "total_assists", nullable = false)
    private int totalAssists = 0;

    @Column(name = "total_coins_earned", nullable = false)
    private int totalCoinsEarned = 0;

    @Column(name = "total_experience", nullable = false)
    private int totalExperience = 0;

    @Column(name = "main_chests_found", nullable = false)
    private int mainChestsFound = 0;

    @Column(name = "small_chests_opened", nullable = false)
    private int smallChestsOpened = 0;

    @Column(name = "monsters_killed", nullable = false)
    private int monstersKilled = 0;

    // === CURRENT PROGRESSION ===
    @Column(name = "current_coins", nullable = false)
    private int currentCoins = 0;

    @Column(name = "current_experience", nullable = false)
    private int currentExperience = 0;

    @Column(name = "player_level", nullable = false)
    private int playerLevel = 1;

    @Column(name = "total_play_time_seconds", nullable = false)
    private int totalPlayTimeSeconds = 0;

    /** ------------- RANKING & PERFORMANCE -------------- **/

    @Column(name = "win_rate", precision = 5, scale = 2)
    private BigDecimal winRate = BigDecimal.ZERO;

    @Column(name = "kill_death_ratio", precision = 5, scale = 2)
    private BigDecimal killDeathRatio = BigDecimal.ZERO;

    @Column(name = "average_score_per_game", precision = 8, scale = 2)
    private BigDecimal averageScorePerGame = BigDecimal.ZERO;

    /** ------------ ACHIEVEMENT TRACKING ------------- **/

    @Column(name = "longest_kill_streak", nullable = false)
    private int longestKillStreak = 0;

    @Column(name = "fastest_victory_seconds", nullable = false)
    private int fastestVictorySeconds = Integer.MAX_VALUE;

    @Column(name = "highest_single_game_score", nullable = false)
    private int highestSingleGameScore = 0;

    @Column(name = "perfect_games", nullable = false)
    private int perfectGames = 0;

    /** ---------------- TIMESTAMPS -------------- **/

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    @Column(name = "last_game_played")
    private LocalDateTime lastGamePlayed;

    public UserStats() {
        this.createdAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    public UserStats(User user) {
        this();
        this.user = user;
    }

    /** ---------- BUSINESS LOGIC METHODS ------------- **/

    /**
     * Update stats after a completed game
     */
    public void updateStatsAfterGame(GameResult result) {
        this.totalGamesPlayed++;

        if (result.isWinner()) {
            this.totalGamesWon++;

            if (result.getGameDurationSeconds() < this.fastestVictorySeconds) {
                this.fastestVictorySeconds = result.getGameDurationSeconds();
            }
        }

        this.totalKills += result.getKills();
        this.totalDeaths += result.getDeaths();
        this.totalAssists += result.getAssists();
        this.totalCoinsEarned += result.getCoinsEarned();
        this.totalExperience += result.getExperienceGained();
        this.currentCoins += result.getCoinsEarned();
        this.currentExperience += result.getExperienceGained();

        this.mainChestsFound += result.getMainChestsFound();
        this.smallChestsOpened += result.getSmallChestsOpened();
        this.monstersKilled += result.getMonstersKilled();

        this.totalPlayTimeSeconds += result.getGameDurationSeconds();

        // Update performance metrics
        updatePerformanceMetrics(result);

        // Update level based on total experience
        updatePlayerLevel();

        this.lastGamePlayed = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Update performance metrics (win rate, K/D ratio, etc.)
     */
    private void updatePerformanceMetrics(GameResult result) {
        // Calculate win rate
        if (totalGamesPlayed > 0) {
            this.winRate = BigDecimal.valueOf(totalGamesWon)
                    .divide(BigDecimal.valueOf(totalGamesPlayed), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        // Calculate K/D ratio
        if (totalDeaths > 0) {
            this.killDeathRatio = BigDecimal.valueOf(totalKills)
                    .divide(BigDecimal.valueOf(totalDeaths), 2, java.math.RoundingMode.HALF_UP);
        } else if (totalKills > 0) {
            this.killDeathRatio = BigDecimal.valueOf(totalKills);
        }

        // Calculate average score
        if (totalGamesPlayed > 0) {
            this.averageScorePerGame = BigDecimal.valueOf(totalExperience)
                    .divide(BigDecimal.valueOf(totalGamesPlayed), 2, java.math.RoundingMode.HALF_UP);
        }

        // Track highest single game score
        if (result.getScore() > this.highestSingleGameScore) {
            this.highestSingleGameScore = result.getScore();
        }

        // Track perfect games (0 deaths)
        if (result.getDeaths() == 0) {
            this.perfectGames++;
        }

        // Track longest kill streak
        if (result.getKillStreak() > this.longestKillStreak) {
            this.longestKillStreak = result.getKillStreak();
        }
    }

    /**
     * Calculate player level based on total experience
     */
    private void updatePlayerLevel() {
        this.playerLevel = Math.max(1, (int) Math.floor(Math.sqrt(totalExperience / 100.0)) + 1);
    }

    /**
     * Check if player can afford a purchase
     */
    public boolean canAfford(int cost) {
        return this.currentCoins >= cost;
    }

    /**
     * Deduct coins for a purchase
     */
    public boolean purchase(int cost) {
        if (canAfford(cost)) {
            this.currentCoins -= cost;
            this.lastUpdated = LocalDateTime.now();
            return true;
        }
        return false;
    }

    /**
     * Add coins (from achievements, bonuses, etc.)
     */
    public void addCoins(int coins) {
        this.currentCoins += coins;
        this.totalCoinsEarned += coins;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Add experience points
     */
    public void addExperience(int experience) {
        this.currentExperience += experience;
        this.totalExperience += experience;
        updatePlayerLevel();
        this.lastUpdated = LocalDateTime.now();
    }

    // === CALCULATED PROPERTIES ===

    /**
     * Get games lost (calculated)
     */
    public int getTotalGamesLost() {
        return totalGamesPlayed - totalGamesWon;
    }

    /**
     * Get average kills per game
     */
    public BigDecimal getAverageKillsPerGame() {
        if (totalGamesPlayed == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(totalKills)
                .divide(BigDecimal.valueOf(totalGamesPlayed), 2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get average deaths per game
     */
    public BigDecimal getAverageDeathsPerGame() {
        if (totalGamesPlayed == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(totalDeaths)
                .divide(BigDecimal.valueOf(totalGamesPlayed), 2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get experience needed for next level
     */
    public int getExperienceForNextLevel() {
        return (int) Math.pow(playerLevel, 2) * 100;
    }

    /**
     * Get experience progress to next level (0-100)
     */
    public int getExperienceProgress() {
        int currentLevelExp = (int) Math.pow(playerLevel - 1, 2) * 100;
        int nextLevelExp = getExperienceForNextLevel();
        int expInCurrentLevel = totalExperience - currentLevelExp;

        if (nextLevelExp == currentLevelExp) return 100;

        return (int) ((double) expInCurrentLevel / (nextLevelExp - currentLevelExp) * 100);
    }

    /**
     * Get total play time in hours
     */
    public double getTotalPlayTimeHours() {
        return totalPlayTimeSeconds / 3600.0;
    }

    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public void setTotalGamesPlayed(int totalGamesPlayed) { this.totalGamesPlayed = totalGamesPlayed; }

    public int getTotalGamesWon() { return totalGamesWon; }
    public void setTotalGamesWon(int totalGamesWon) { this.totalGamesWon = totalGamesWon; }

    public int getTotalKills() { return totalKills; }
    public void setTotalKills(int totalKills) { this.totalKills = totalKills; }

    public int getTotalDeaths() { return totalDeaths; }
    public void setTotalDeaths(int totalDeaths) { this.totalDeaths = totalDeaths; }

    public int getTotalAssists() { return totalAssists; }
    public void setTotalAssists(int totalAssists) { this.totalAssists = totalAssists; }

    public int getTotalCoinsEarned() { return totalCoinsEarned; }
    public void setTotalCoinsEarned(int totalCoinsEarned) { this.totalCoinsEarned = totalCoinsEarned; }

    public int getTotalExperience() { return totalExperience; }
    public void setTotalExperience(int totalExperience) { this.totalExperience = totalExperience; }

    public int getMainChestsFound() { return mainChestsFound; }
    public void setMainChestsFound(int mainChestsFound) { this.mainChestsFound = mainChestsFound; }

    public int getSmallChestsOpened() { return smallChestsOpened; }
    public void setSmallChestsOpened(int smallChestsOpened) { this.smallChestsOpened = smallChestsOpened; }

    public int getMonstersKilled() { return monstersKilled; }
    public void setMonstersKilled(int monstersKilled) { this.monstersKilled = monstersKilled; }

    public int getCurrentCoins() { return currentCoins; }
    public void setCurrentCoins(int currentCoins) { this.currentCoins = currentCoins; }

    public int getCurrentExperience() { return currentExperience; }
    public void setCurrentExperience(int currentExperience) { this.currentExperience = currentExperience; }

    public int getPlayerLevel() { return playerLevel; }
    public void setPlayerLevel(int playerLevel) { this.playerLevel = playerLevel; }

    public int getTotalPlayTimeSeconds() { return totalPlayTimeSeconds; }
    public void setTotalPlayTimeSeconds(int totalPlayTimeSeconds) { this.totalPlayTimeSeconds = totalPlayTimeSeconds; }

    public BigDecimal getWinRate() { return winRate; }
    public void setWinRate(BigDecimal winRate) { this.winRate = winRate; }

    public BigDecimal getKillDeathRatio() { return killDeathRatio; }
    public void setKillDeathRatio(BigDecimal killDeathRatio) { this.killDeathRatio = killDeathRatio; }

    public BigDecimal getAverageScorePerGame() { return averageScorePerGame; }
    public void setAverageScorePerGame(BigDecimal averageScorePerGame) { this.averageScorePerGame = averageScorePerGame; }

    public int getLongestKillStreak() { return longestKillStreak; }
    public void setLongestKillStreak(int longestKillStreak) { this.longestKillStreak = longestKillStreak; }

    public int getFastestVictorySeconds() { return fastestVictorySeconds; }
    public void setFastestVictorySeconds(int fastestVictorySeconds) { this.fastestVictorySeconds = fastestVictorySeconds; }

    public int getHighestSingleGameScore() { return highestSingleGameScore; }
    public void setHighestSingleGameScore(int highestSingleGameScore) { this.highestSingleGameScore = highestSingleGameScore; }

    public int getPerfectGames() { return perfectGames; }
    public void setPerfectGames(int perfectGames) { this.perfectGames = perfectGames; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public LocalDateTime getLastGamePlayed() { return lastGamePlayed; }
    public void setLastGamePlayed(LocalDateTime lastGamePlayed) { this.lastGamePlayed = lastGamePlayed; }
}