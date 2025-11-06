package com.mimicry.Lobbies;

import com.mimicry.Game.Model.Game;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Author: Abby Taylor
 * Editor: Anna Hlusak
 *      Note from editor: Due to the structure of the websocket and its functionality as a "waiting room", there were
 *      some modifications made to the Lobbies table such that it processes the needed information. Upon development,
 *      I have created a backup of the unedited lobbies setup in case it is required in the future.
 * Date: 10/03/2025
 *
 * Lobbies class implements and constructs all fields for the Lobbies table. Connecting to mySQL, the "lobbies" will populate
 * with all fields labeled as Column in it.
 * There are two constructors, one public Lobbies and one private Lobbies. The public one does not take in a parameter for
 * ownerId whereas the private lobby does. This ensures that if a User were to make a lobby and make it private, they are the
 * owner of said lobby so that they can spread the code for it to their friends via other communication resources outside
 * of the Mimicry app.
 */
@Entity
public class Lobbies {

    public enum LobbyStatus {
        WAITING,
        STARTING,
        IN_GAME,
        COMPLETED
    }

    /**
     * Creates a general id number to reference the Lobbies object by later in LobbiesController.
     * Increments by one automatically when a new Lobbies object is made regardless of
     * public or private status.
     * This field must not be null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Added by editor Anna. This will contain the lobby name should it possess one. If the user
     * chooses not to label it, it will default to the id generated as shown above.
     * NOTE: NOT SURE THIS WILL BE IMPLEMENTED JUST YET - NOT SUPER NECESSARY
     */
    @Column
    private String name;

//    /**
//     * Creates a field for keeping track of a player count in order to ensure that a Lobbies
//     * object does not have more than the max players allowed, which is 4.
//     */
//    @Column(name = "player_count")
//    private int playerCount;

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

    /**
     * Added by editor Anna. This will default the lobby status to waiting, before the game has
     * been started.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LobbyStatus status = LobbyStatus.WAITING;

    /**
     * Added by editor Anna. Used to support the LobbyParticipants table and account for the players.
     */
    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<LobbyParticipants> participants = new HashSet<>();

    /**
     * MAX_PLAYERS is used as a basic check to make sure any Lobbies object does not go over
     * four players at a time.
     */
    private final int MAX_PLAYERS = 4;

    /**
     * Expresses a variable of an active game.
     */
    @OneToOne(mappedBy = "lobby", cascade = CascadeType.ALL)
    private Game activeGame;

    /**
     * Relays when the lobby was CREATED.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * This method ensures that the {@code createdAt} timestamp is
     * initialized with the current system time if it has not already
     * been set. This prevents null values in the {@code created_at}
     * column and guarantees that every {@link Lobbies} record stores
     * the time it was first created.
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /**
     * Relays when the game itself was STARTED.
     */
    @Column(name = "game_started_at")
    private LocalDateTime gameStartedAt;

    /**
     * This Lobbies constructor is for the public objects only.
     * Each lobby is not private and gets a randomized six digit lobbyCode.
     * There is also the initialize of playerCount to zero since no one is joined yet.
     */
    public Lobbies() {
        //public room
        this.isPrivate = false;
        //random six digit code
        this.lobbyCode = (int) (Math.random() * 900000) + 100000;
        //playerCount is zero at the moment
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
    public Lobbies(Long ownerId, boolean isPrivate){
        this();
        this.isPrivate = true;
        this.lobbyCode = (int) (Math.random() * 900000) + 100000;
        this.ownerId = ownerId;
    }

    /**
     * The two below function makes sure that the playerCount of a Lobbies object is not four or more, and
     * adds a player to the count if so.
     *
     * @return boolean true or false
     */
    public boolean addParticipant(LobbyParticipants participant) {
        if (getCurrentPlayerCount() < MAX_PLAYERS) {
            participants.add(participant);
            return true;
        }
        return false;
    }

    /**
     * This function makes sure that the playerCount is a valid above zero number and removes
     * a player to the count if so.
     */
    public void removeParticipant(LobbyParticipants participant) {
        participants.remove(participant);
    }

    /**
     * When called, sets the status of a given lobby to in-game and starts the operations of the game session.
     * @param game
     */
    public void startGame(Game game) {
        this.status = LobbyStatus.IN_GAME;
        this.activeGame = game;
        this.gameStartedAt = LocalDateTime.now();
        this.participants.clear();
    }

    /**
     * When called, sets the status of a given lobby to completed indicating the round has concluded.
     */
    public void completeGame() {
        this.status = LobbyStatus.COMPLETED;
    }

    /**
     * Validates whether or not the game can be started in a given lobby,
     */
    public boolean canStartGame() {
        return status == LobbyStatus.WAITING &&
                getCurrentPlayerCount() >= 2 &&
                getCurrentPlayerCount() <= getMaxPlayers();
    }

    /**
     * Traditional getters and setters for each parameter field intialized or defined in
     * the Lobbies class
     */
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getLobbyCode() { return lobbyCode; }
    public void setLobbyCode(int lobbyCode) { this.lobbyCode = lobbyCode; }
    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public LobbyStatus getStatus() { return status; }
    public void setStatus(LobbyStatus status) { this.status = status; }
    public Game getActiveGame() { return activeGame; }
    public void setActiveGame(Game activeGameSession) { this.activeGame = activeGame; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getGameStartedAt() { return gameStartedAt; }
    public void setGameStartedAt(LocalDateTime gameStartedAt) { this.gameStartedAt = gameStartedAt; }
    public int getMaxPlayers() { return MAX_PLAYERS; }
    public int getCurrentPlayerCount() { return participants.size(); }
}