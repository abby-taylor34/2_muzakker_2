package com.mimicry.GameParticipants;

import com.mimicry.Game.Domain.Game;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Tracks each game participant over a respective game, keeping track of various stats
 * including their score, kills, et cetera.
 */
@Entity
@Table(name = "game_participants")
public class GameParticipants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "participant_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "score", nullable = false)
    private int score = 0;

    @Column(name = "kills", nullable = false)
    private int kills = 0;

    @Column(name = "deaths", nullable = false)
    private int deaths = 0;

    @Column(name = "exp_gained", nullable = false)
    private int expGained = 0;

    @Column(name = "placement", nullable = false)
    private int placement = 0;

    @Column(name = "is_alive", nullable = false)
    private boolean isAlive = true;

    @Column(name = "has_main_chest", nullable = false)
    private boolean hasMainChest = false;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    public GameParticipants() {}

    public GameParticipants(Game game, User user) {
        this.game = game;
        this.user = user;
        this.score = 0;
        this.kills = 0;
        this.deaths = 0;
        this.isAlive = true;
        this.joinedAt = LocalDateTime.now();
    }

    public void recordDeath() {
        this.deaths++;
        this.isAlive = false;
    }

    public void recordKill() {
        this.kills++;
        this.score += 100; // Example scoring
    }

    public void addExperience(int exp) {
        this.expGained += exp;
        this.score += exp;
    }

    /** Getters and Setters **/
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game gameSession) { this.game = gameSession; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }
    public int getDeaths() { return deaths; }
    public void setDeaths(int deaths) { this.deaths = deaths; }
    public int getExperienceGained() { return expGained; }
    public void setExperienceGained(int expGained) { this.expGained = expGained; }
    public int getPlacement() { return placement; }
    public void setPlacement(int placement) { this.placement = placement; }
    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { isAlive = alive; }
    public boolean isHasMainChest() { return hasMainChest; }
    public void setHasMainChest(boolean hasMainChest) { this.hasMainChest = hasMainChest; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
    public LocalDateTime getLeftAt() { return leftAt; }
    public void setLeftAt(LocalDateTime leftAt) { this.leftAt = leftAt; }
}