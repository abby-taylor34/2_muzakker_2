package com.mimicry.UserStats;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Represents the result of a single game for a player.
 * Stores detailed statistics such as kills, deaths, assists, score, and rewards.
 * Includes the timestamp of when the game ended.
 *
 */
@Data
public class GameResult {
    private boolean winner;
    private int placement;
    private int kills;
    private int deaths;
    private int assists;
    private int coinsEarned;
    private int experienceGained;
    private int score;
    private int killStreak;
    private int mainChestsFound;
    private int smallChestsOpened;
    private int monstersKilled;
    private int gameDurationSeconds;
    private LocalDateTime gameEndedAt;

    public GameResult() {
        this.gameEndedAt = LocalDateTime.now();
    }

    // Builder pattern for easy creation
    public static class Builder {
        private final GameResult result = new GameResult();

        public Builder setWinner(boolean winner) {
            result.winner = winner;
            return this;
        }

        public Builder setPlacement(int placement) {
            result.placement = placement;
            return this;
        }

        public Builder setKills(int kills) {
            result.kills = kills;
            return this;
        }

        public Builder setDeaths(int deaths) {
            result.deaths = deaths;
            return this;
        }

        public Builder setAssists(int assists) {
            result.assists = assists;
            return this;
        }

        public Builder setCoinsEarned(int coinsEarned) {
            result.coinsEarned = coinsEarned;
            return this;
        }

        public Builder setExperienceGained(int experienceGained) {
            result.experienceGained = experienceGained;
            return this;
        }

        public Builder setScore(int score) {
            result.score = score;
            return this;
        }

        public Builder setKillStreak(int killStreak) {
            result.killStreak = killStreak;
            return this;
        }

        public Builder setMainChestsFound(int mainChestsFound) {
            result.mainChestsFound = mainChestsFound;
            return this;
        }

        public Builder setSmallChestsOpened(int smallChestsOpened) {
            result.smallChestsOpened = smallChestsOpened;
            return this;
        }

        public Builder setMonstersKilled(int monstersKilled) {
            result.monstersKilled = monstersKilled;
            return this;
        }

        public Builder setGameDurationSeconds(int gameDurationSeconds) {
            result.gameDurationSeconds = gameDurationSeconds;
            return this;
        }

        public GameResult build() {
            return result;
        }
    }
}