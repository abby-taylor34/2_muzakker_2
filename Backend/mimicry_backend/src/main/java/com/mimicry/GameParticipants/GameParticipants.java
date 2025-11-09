package com.mimicry.GameParticipants;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mimicry.Game.Game;
import com.mimicry.User.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a player's participation record in a specific {@link Game}.
 *
 * This entity stores per-player performance data such as experience points (XP),
 * survival time, monsters killed, and chests opened during the match. It also tracks
 * connection status and timestamps for when the player joined and left the game.
 *
 * A new {@code GameParticipants} record is typically created when a game starts,
 * linking a {@link User} to a {@link Game}. When the game ends, the record is updated
 * with the player's final statistics and completion status.
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "game_participants")
public class GameParticipants {

    /** Unique identifier for the game participation record. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Reference to the {@link Game} entity this participant is associated with. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    /** Reference to the {@link User} who is participating in the game. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** The player's total experience points (XP) at the end of the game. */
    @Column(name = "final_xp", nullable = false)
    private int finalXp = 0;

    /** The player's final position (e.g., 1st, 2nd, 3rd) at game completion. */
    @Column(name = "final_position")
    private Integer finalPosition;

    /** The number of seconds the player survived during the game. */
    @Column(name = "survival_time_seconds")
    private Integer survivalTimeSeconds;

    /** Total number of monsters killed by the player. */
    @Column(name = "monsters_killed", nullable = false)
    private int monstersKilled = 0;

    /** Total number of chests opened by the player. */
    @Column(name = "chests_opened", nullable = false)
    private int chestsOpened = 0;

    /** Indicates whether the player opened the main chest. */
    @Column(name = "main_chest_opened", nullable = false)
    private boolean mainChestOpened = false;

    /** Timestamp when the player joined the game. */
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    /** Timestamp when the player left the game. */
    @Column(name = "left_at")
    private LocalDateTime leftAt;

    /** The player's completion status (e.g., playing, completed, disconnected). */
    @Enumerated(EnumType.STRING)
    @Column(name = "completion_status", nullable = false)
    private CompletionStatus completionStatus = CompletionStatus.PLAYING;

    /**
     * Enumeration of possible completion statuses for a participant.
     */
    public enum CompletionStatus {
        /** The player is actively participating in the game. */
        PLAYING,

        /** The player completed the game successfully. */
        COMPLETED,

        /** The player was disconnected before finishing the game. */
        DISCONNECTED,

        /** The player left or quit the game early. */
        ABANDONED
    }

    /** Default constructor for JPA. */
    public GameParticipants() {}

    /**
     * Constructs a new participant record for a given {@link Game} and {@link User}.
     *
     * @param game the game the player is participating in
     * @param user the player associated with this record
     */
    public GameParticipants(Game game, User user) {
        this.game = game;
        this.user = user;
        this.joinedAt = LocalDateTime.now();
        this.completionStatus = CompletionStatus.PLAYING;
    }

    // ---------------------- Business Logic Methods ----------------------

    /**
     * Marks the player as having completed the game, recording their final statistics.
     *
     * @param finalXp the final XP earned by the player
     * @param finalPosition the player's final placement (e.g., 1 for first place)
     * @param survivalTimeSeconds the number of seconds the player survived
     */
    public void completeGame(int finalXp, int finalPosition, int survivalTimeSeconds) {
        this.finalXp = finalXp;
        this.finalPosition = finalPosition;
        this.survivalTimeSeconds = survivalTimeSeconds;
        this.completionStatus = CompletionStatus.COMPLETED;
        this.leftAt = LocalDateTime.now();
    }

    /**
     * Marks the player as disconnected from the game prematurely.
     */
    public void markAsDisconnected() {
        if (this.completionStatus == CompletionStatus.PLAYING) {
            this.completionStatus = CompletionStatus.DISCONNECTED;
            this.leftAt = LocalDateTime.now();
        }
    }

    /**
     * Marks the player as having abandoned the game voluntarily.
     */
    public void markAsAbandoned() {
        if (this.completionStatus == CompletionStatus.PLAYING) {
            this.completionStatus = CompletionStatus.ABANDONED;
            this.leftAt = LocalDateTime.now();
        }
    }

    /**
     * Increments the count of monsters killed by the player.
     */
    public void incrementMonstersKilled() {
        this.monstersKilled++;
    }

    /**
     * Increments the number of chests opened by the player.
     *
     * @param isMainChest true if the chest opened was the main chest
     */
    public void incrementChestsOpened(boolean isMainChest) {
        this.chestsOpened++;
        if (isMainChest) {
            this.mainChestOpened = true;
        }
    }

    // ---------------------- Getters and Setters ----------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public int getFinalXp() { return finalXp; }
    public void setFinalXp(int finalXp) { this.finalXp = finalXp; }

    public Integer getFinalPosition() { return finalPosition; }
    public void setFinalPosition(Integer finalPosition) { this.finalPosition = finalPosition; }

    public Integer getSurvivalTimeSeconds() { return survivalTimeSeconds; }
    public void setSurvivalTimeSeconds(Integer survivalTimeSeconds) { this.survivalTimeSeconds = survivalTimeSeconds; }

    public int getMonstersKilled() { return monstersKilled; }
    public void setMonstersKilled(int monstersKilled) { this.monstersKilled = monstersKilled; }

    public int getChestsOpened() { return chestsOpened; }
    public void setChestsOpened(int chestsOpened) { this.chestsOpened = chestsOpened; }

    public boolean isMainChestOpened() { return mainChestOpened; }
    public void setMainChestOpened(boolean mainChestOpened) { this.mainChestOpened = mainChestOpened; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public LocalDateTime getLeftAt() { return leftAt; }
    public void setLeftAt(LocalDateTime leftAt) { this.leftAt = leftAt; }

    public CompletionStatus getCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(CompletionStatus completionStatus) { this.completionStatus = completionStatus; }
}
