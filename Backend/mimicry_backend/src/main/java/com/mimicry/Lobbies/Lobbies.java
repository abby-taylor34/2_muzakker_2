package com.mimicry.Lobbies;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Author: Abby Taylor
 * Date: 10/03/2025
 *
 * Lobbies class implements and constructs all fields for the Lobbies table. Connecting to mySQL, the "lobbies" will populate
 * with all fields labeled as Column in it.
 * There are two constructors, one public Lobbies and one private Lobbies. The public one does not take in a parameter for
 * ownerId whereas the private lobby does. This ensures that if a User were to make a lobby and make it private, they are the
 * owner of said lobby so that they can spread the code for it to their friends via other communication resources outside
 * of the Mimicry app.
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "lobbies")
public class Lobbies {

    public enum LobbyStatus {
        WAITING, STARTING, IN_GAME, COMPLETED
    }

    /**
     * Creates a general id number to reference the Lobbies object by later in LobbiesController.
     * Increments by one automatically when a new Lobbies object is made regardless of
     * public or private status.
     * This field must not be null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Added by Anna. Should the user name their lobby, reference this variable.
     */
    @Column(name = "name")
    private String name;

    /**
     * Creates a field for keeping track of a player count in order to ensure that a Lobbies
     * object does not have more than the max players allowed, which is 4.
     */
    @Transient
    @Column(name = "player_count")
    private int playerCount;

    /**
     * Creates a field to assign a randomized six number code for the Lobbies object.
     * This code is what other users/players will use to login to their private
     * lobby with friends.
     * This field cannot be null and it must be unique.
     */
    @Column(name = "lobby_code",  nullable = false, unique = true)
    private int lobbyCode;

    /**
     * Creates a field to assign a boolean reflecting the private status of the Lobbies object.
     * If true, the lobby is private and vice versa.
     * This field is changed in various LobbiesController methods.
     */
    @Column(name = "is_private")
    private boolean isPrivate;

    /**
     * Creates a field to keep track of which User is the owner of a private lobby.
     * This ensures that we can find which user is specifcally owning a lobby in case of needing to
     * fetch by ownerId or the owner's username.
     */
    @Column(name = "room_owner_id")
    private Long ownerId;

    /** ALL BELOW ARE IN DEVELOPMENT **/

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LobbyStatus status = LobbyStatus.WAITING;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "game_started_at")
    private LocalDateTime gameStartedAt;

    @Column(name = "max_players", nullable = false)
    private int maxPlayers = 4;

    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LobbyParticipants> participants = new ArrayList<>();

    /**
     * This Lobbies constructor is for the public objects only.
     * Each lobby is not private and gets a randomized six digit lobbyCode.
     * There is also the initialize of playerCount to zero since no one is joined yet.
     */
    public Lobbies() {
        //public room
        this.isPrivate = false;
        this.lobbyCode = (int) (Math.random() * 900000) + 100000;
        this.playerCount = 0;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * This Lobbies constructor is for the private objects only.
     * Each lobby is private adn has a randomized six digit lobbyCode.
     * Each lobby also gets a six digit randomized code, one player since the owner counts as a
     * player, and the ownerId attached to the lobby.
     *
     * @param ownerId
     */
    public Lobbies(Long ownerId){
        this();
        this.isPrivate = true;
        this.lobbyCode = (int) (Math.random() * 900000) + 100000;
        this.playerCount = 1;
        this.ownerId = ownerId;
    }

    /**
     * Checks if you can add a player to a given lobby. Assists WebSocket management.
     */
    public boolean canAddPlayer() {
        return playerCount < maxPlayers && status == LobbyStatus.WAITING;
    }

    /**
     * This function makes sure that the playerCount of a Lobbies object is not four or more, and
     * adds a player to the count if so.
     *
     * @return boolean true or false
     */
    public synchronized boolean addPlayer(LobbyParticipants participant) {
        if (canAddPlayer()) {
            playerCount++;
            return true;
        }
        return false;
    }

    /**
     * This function makes sure that the playerCount is a valid above zero number and removes
     * a player to the count if so.
     */
    public synchronized void removePlayer() {
        if (playerCount > 0) {
            playerCount--;
        }
    }

    /**
     * Validates whether or not you can start the game.
     * Requires that the lobby status is waiting, that you have
     * between 2 to 4 players.
     */
//    public boolean canStartGame() {
//        return status == LobbyStatus.WAITING &&
//                playerCount >= 2 &&
//                playerCount <= maxPlayers;
//    }

    public boolean canStartGame() {
        return status == LobbyStatus.WAITING &&
                playerCount >= 1 &&
                playerCount <= maxPlayers;
    }

    /**
     * Starts the game from the lobby, switching the status
     * to show the lobby is in a game. Also, marks time of start.
     */
    public void startGame() {
        this.status = LobbyStatus.IN_GAME;
        this.gameStartedAt = LocalDateTime.now();
    }

    /**
     * Changes the status of a lobby's game to complete.
     */
    public void completeGame() {
        this.status = LobbyStatus.COMPLETED;
    }

    /**
     * Traditional getters and setters for each parameter field intialized or defined in
     * the Lobbies class
     */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(int lobbyCode) {
        this.lobbyCode = lobbyCode;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public LobbyStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getGameStartedAt() {
        return gameStartedAt;
    }

    public void setGameStartedAt() {
        this.gameStartedAt = gameStartedAt;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<LobbyParticipants> getParticipants() {
        return participants;
    }

    public void setParticipants(List<LobbyParticipants> participants) {
        this.participants = participants;
    }

    public void setStatus(LobbyStatus status) {
        this.status = status;
    }

    public void setGameStartedAt(LocalDateTime gameStartedAt) {
        this.gameStartedAt = gameStartedAt;
    }

}
