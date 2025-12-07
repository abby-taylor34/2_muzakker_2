package com.mimicry.Game;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Maps.Maps;
import com.mimicry.User.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a game instance that is created from a lobby and tracks
 * its status, start/end times, duration, and winner.
 *
 * Each game is associated with a lobby and maintains its own state
 * through a key-value map, which can be used to persist transient data
 * about gameplay or progress.
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "games")
public class Game {

    /**
     * Enum representing the status of the game lifecycle.
     */
    public enum GameStatus {
        /** The game has been created but not yet started. */
        PENDING,
        /** The game is currently active and ongoing. */
        ACTIVE,
        /** The game has ended and results are finalized. */
        COMPLETED
    }

    /** The unique ID of the game. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "game_id")
    private Long gameId;

    /** The lobby associated with this game. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    @JsonIgnoreProperties({"participants"})
    private Lobbies lobby;

    /** The randomly selected map **/
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "map_id")
    private Maps map;

    /** The timestamp marking when the game started. */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /** The timestamp marking when the game ended. */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /** The current status of the game (PENDING, ACTIVE, or COMPLETED). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GameStatus status = GameStatus.PENDING;

    /** The user who won the game, if applicable. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_user_id")
    private User winner;

    /** The total duration of the game in seconds. */
    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    /** Contains the participants of each given game **/
    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"game"})
    private List<GameParticipants> participants = new ArrayList<>();

    /**
     * A map storing key-value pairs that represent the current game state.
     * Can be used to persist transient or dynamic game information.
     */
    @ElementCollection
    @CollectionTable(name = "game_session_state", joinColumns = @JoinColumn(name = "game_session_id"))
    @MapKeyColumn(name = "state_key")
    @Column(name = "state_value")
    private Map<String, String> gameState = new HashMap<>();

    /** Default constructor for JPA. */
    public Game() {}

    /**
     * Constructs a new game instance linked to the specified lobby.
     *
     * @param lobby the lobby from which the game originates
     */
    public Game(Lobbies lobby) {
        this.lobby = lobby;
        this.status = GameStatus.PENDING;
    }

    /**
     * Starts the game by setting its status to ACTIVE
     * and recording the start timestamp.
     */
    public void startGame() {
        this.status = GameStatus.ACTIVE;
        this.startTime = LocalDateTime.now();
    }

    /**
     * Ends the game, records the end timestamp, assigns the winner,
     * and calculates the total duration of the game.
     *
     * @param winner the user who won the game
     */
    public void endGame(User winner) {
        this.status = GameStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
        this.winner = winner;

        if (startTime != null && endTime != null) {
            this.durationSeconds = (int) java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }

    /** @return the unique ID of the game */
    public Long getGameId() { return gameId; }

    /** @param id the unique ID to set */
    public void setGameId(Long id) { this.gameId = id; }

    /** @return the associated lobby */
    public Lobbies getLobbyId() { return lobby; }

    /** @param lobby the lobby to associate with this game */
    public void setLobbyId(Lobbies lobby) { this.lobby = lobby; }

    /** @return the associated map */
    public Maps getMapId() { return map; }

    /** the map to associate with this game */
    public void setMapId() { this.map = map; }

    /** @return the current game status */
    public GameStatus getStatus() { return status; }

    /** @param status the game status to set */
    public void setStatus(GameStatus status) { this.status = status; }

    /** @return the time the game started */
    public LocalDateTime getStartTime() { return startTime; }

    /** @param startTime the start time to set */
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    /** @return the time the game ended */
    public LocalDateTime getEndTime() { return endTime; }

    /** @param endTime the end time to set */
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    /** @return the total duration of the game in seconds */
    public Integer getDurationSeconds() { return durationSeconds; }

    /** @param durationSeconds the duration of the game in seconds */
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }

    /** @return a map representing the current game state */
    public Map<String, String> getGameState() { return gameState; }

    /** @param gameState a map representing the current game state */
    public void setGameState(Map<String, String> gameState) { this.gameState = gameState; }

    /** @return the user who won the game */
    public User getWinner() { return winner; }

    /** @param winner the user who won the game */
    public void setWinner(User winner) { this.winner = winner; }

    /** @return the participants in a game **/
    public List<GameParticipants> getParticipants() {
        return participants;
    }

    /** sets participants **/
    public void setParticipants() {
        this.participants = participants;
    }
}
