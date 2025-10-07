package com.mimicry.Lobbies;


import jakarta.persistence.*;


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
@Entity
@Table(name = "lobbies")
public class Lobbies {
    /**
     * Creates a general id number to reference the Lobbies object by later in LobbiesController.
     * Increments by one automatically when a new Lobbies object is made regardless of
     * public or private status.
     * This field must not be null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private int id;

    /**
     * Creates a field for keeping track of a player count in order to ensure that a Lobbies
     * object does not have more than the max players allowed, which is 4.
     */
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

    /**
     * MAX_PLAYERS is used as a basic check to make sure any Lobbies object does not go over
     * four players at a time.
     */
    private final int MAX_PLAYERS = 4;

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
        this.playerCount = 0;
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
        this.isPrivate = true;
        this.lobbyCode = (int) (Math.random() * 900000) + 100000;
        this.playerCount = 1; //since the owner is one player
        this.ownerId = ownerId;
    }

    /**
     * This function makes sure that the playerCount of a Lobbies object is not four or more, and
     * adds a player to the count if so.
     *
     * @return boolean true or false
     */
    public synchronized boolean addPlayer() {
        if (playerCount < MAX_PLAYERS) {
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
     * Traditional getters and setters for each parameter field intialized or defined in
     * the Lobbies class
     */
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

}
