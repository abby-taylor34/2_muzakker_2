package com.mimicry.Game;

import com.mimicry.Lobbies.Lobbies;
// import com.mimicry.Map.Map;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * (JAVADOC DESCRIPTION HERE)
 */
@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "game_id")
    private Long gameId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private Lobbies lobby;

    /**
     * Thinking we may want to consider a map table that translates info and selection for backend!
     */
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "map_id", nullable = false)
//    private Map map;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GameStatus status = GameStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_user_id")
    private User winner;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    public Game() {}

//    public Game(Lobbies lobby, Map map) {
//        this.lobby = lobby;
//        this.map = map;
//        this.status = GameStatus.PENDING;
//    }

    /**
     * Getters for the Game class
     */
    public Long getGameId() { return gameId; }
    public Lobbies getLobby() { return lobby; }
//    public Map getMap() { return map; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public GameStatus getStatus() { return status; }
    public User getWinner() { return winner; }
    public Integer getDurationSeconds() { return durationSeconds; }

    /**
     * Setters for the Game class
     */
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public void setLobby(Lobbies lobby) { this.lobby = lobby; }
//    public void setMap(Map map) { this.map = map; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setStatus(GameStatus status) { this.status = status; }
    public void setWinner(User winner) { this.winner = winner; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
}
