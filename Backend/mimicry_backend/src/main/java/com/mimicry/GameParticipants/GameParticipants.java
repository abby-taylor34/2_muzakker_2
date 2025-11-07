package com.mimicry.GameParticipants;

import com.mimicry.Game.Game;
import com.mimicry.User.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_participants")
public class GameParticipants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "final_xp", nullable = false)
    private int finalXp = 0;

    @Column(name = "final_position")
    private Integer finalPosition; // 1st, 2nd, 3rd, etc.

    @Column(name = "survival_time_seconds")
    private Integer survivalTimeSeconds;

    @Column(name = "monsters_killed", nullable = false)
    private int monstersKilled = 0;

    @Column(name = "chests_opened", nullable = false)
    private int chestsOpened = 0;

    @Column(name = "main_chest_opened", nullable = false)
    private boolean mainChestOpened = false;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "completion_status", nullable = false)
    private CompletionStatus completionStatus = CompletionStatus.PLAYING;

    public enum CompletionStatus {
        PLAYING, COMPLETED, DISCONNECTED, ABANDONED
    }

    // Constructors
    public GameParticipants() {}

    public GameParticipants(Game game, User user) {
        this.game = game;
        this.user = user;
        this.joinedAt = LocalDateTime.now();
        this.completionStatus = CompletionStatus.PLAYING;
    }

    // Business methods
    public void completeGame(int finalXp, int finalPosition, int survivalTimeSeconds) {
        this.finalXp = finalXp;
        this.finalPosition = finalPosition;
        this.survivalTimeSeconds = survivalTimeSeconds;
        this.completionStatus = CompletionStatus.COMPLETED;
        this.leftAt = LocalDateTime.now();
    }

    public void markAsDisconnected() {
        if (this.completionStatus == CompletionStatus.PLAYING) {
            this.completionStatus = CompletionStatus.DISCONNECTED;
            this.leftAt = LocalDateTime.now();
        }
    }

    public void markAsAbandoned() {
        if (this.completionStatus == CompletionStatus.PLAYING) {
            this.completionStatus = CompletionStatus.ABANDONED;
            this.leftAt = LocalDateTime.now();
        }
    }

    public void incrementMonstersKilled() {
        this.monstersKilled++;
    }

    public void incrementChestsOpened(boolean isMainChest) {
        this.chestsOpened++;
        if (isMainChest) {
            this.mainChestOpened = true;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getFinalXp() {
        return finalXp;
    }

    public void setFinalXp(int finalXp) {
        this.finalXp = finalXp;
    }

    public Integer getFinalPosition() {
        return finalPosition;
    }

    public void setFinalPosition(Integer finalPosition) {
        this.finalPosition = finalPosition;
    }

    public Integer getSurvivalTimeSeconds() {
        return survivalTimeSeconds;
    }

    public void setSurvivalTimeSeconds(Integer survivalTimeSeconds) {
        this.survivalTimeSeconds = survivalTimeSeconds;
    }

    public int getMonstersKilled() {
        return monstersKilled;
    }

    public void setMonstersKilled(int monstersKilled) {
        this.monstersKilled = monstersKilled;
    }

    public int getChestsOpened() {
        return chestsOpened;
    }

    public void setChestsOpened(int chestsOpened) {
        this.chestsOpened = chestsOpened;
    }

    public boolean isMainChestOpened() {
        return mainChestOpened;
    }

    public void setMainChestOpened(boolean mainChestOpened) {
        this.mainChestOpened = mainChestOpened;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public LocalDateTime getLeftAt() {
        return leftAt;
    }

    public void setLeftAt(LocalDateTime leftAt) {
        this.leftAt = leftAt;
    }

    public CompletionStatus getCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(CompletionStatus completionStatus) {
        this.completionStatus = completionStatus;
    }
}