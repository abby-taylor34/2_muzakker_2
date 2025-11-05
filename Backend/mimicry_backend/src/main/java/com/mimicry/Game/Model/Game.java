package com.mimicry.Game.Model;

import com.mimicry.Game.Domain.Enums.GameStatus;
import com.mimicry.Lobbies.Lobbies;
// import com.mimicry.Map.Map;
import com.mimicry.Maps.Maps;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Author: Anna Hlusak
 *
 * Entity representing a single game session within a lobby.
 *
 * Each Game stores information about:
 *     The lobby it originated from
 *     The selected map for the session
 *     The start and end times
 *     The game status (PENDING, ACTIVE, COMPLETED)
 *     The winner of the game
 *     Duration in seconds
 *     Optional game state stored as a key-value map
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "map_id", nullable = false)
    private Maps map;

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

    public Game(Lobbies lobby, Maps map) {
        this.lobby = lobby;
        this.map = map;
        this.status = GameStatus.PENDING;
    }

    public void startGame() {
        this.status = GameStatus.ACTIVE;
        this.startTime = LocalDateTime.now();
    }

    public void endGame(Long winnerUserId) {
        this.status = GameStatus.COMPLETED;
        this.endTime = LocalDateTime.now();

        if (startTime != null && endTime != null) {
            this.durationSeconds = (int) java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }

    @ElementCollection
    @CollectionTable(name = "game_session_state", joinColumns = @JoinColumn(name = "game_session_id"))
    @MapKeyColumn(name = "state_key")
    @Column(name = "state_value")
    private Map<String, String> gameState = new HashMap<>();

    /**
     * Getters and setters for the Game class
     */
    public Long getGameId() { return gameId; }
    public void setGameId(Long id) { this.gameId = id; }
    public Lobbies getLobby() { return lobby; }
    public void setLobby(Lobbies lobby) { this.lobby = lobby; }
    public Maps getMap() { return map; }
    public void setMap(Maps map) { this.map = map; }
    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public Map<String, String> getGameState() { return gameState; }
    public void setGameState(Map<String, String> gameState) { this.gameState = gameState; }
    public User getWinner() { return winner; }
    public void setWinner(User winner) { this.winner = winner; }
}