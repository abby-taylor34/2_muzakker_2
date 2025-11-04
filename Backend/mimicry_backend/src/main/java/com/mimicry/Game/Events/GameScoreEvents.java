package com.mimicry.Game.Events;

import com.mimicry.Game.Domain.Game;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

// POTENTIALLY SET FOR DELETION!

/**
 * Author: Anna Hlusak
 *
 * Entity representing a single scoring event that occurred during a game.
 * Each record stores which game it happened in, which user earned the points,
 * what type of score it was, the value awarded, and when it occurred.
 */
@Entity
@Table(name = "scoring_events")
public class GameScoreEvents {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scoring_event_id")
    private Long scoringEventId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private GameScoreType type;

    @Column(name = "value", nullable = false)
    private int value;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    public GameScoreEvents() {}

    public GameScoreEvents(Game game, User user, GameScoreType type, int value) {
        this.game = game;
        this.user = user;
        this.type = type;
        this.value = value;
        this.timestamp = LocalDateTime.now();
    }

    public Long getScoringEventId() { return scoringEventId; }
    public Game getGame() { return game; }
    public User getUser() { return user; }
    public GameScoreType getType() { return type; }
    public int getValue() { return value; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setScoringEventId(Long scoringEventId) { this.scoringEventId = scoringEventId; }
    public void setGame(Game game) { this.game = game; }
    public void setUser(User user) { this.user = user; }
    public void setType(GameScoreType type) { this.type = type; }
    public void setValue(int value) { this.value = value; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
