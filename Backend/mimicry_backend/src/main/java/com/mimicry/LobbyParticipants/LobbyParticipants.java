package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Represents a participant (player) in a lobby. Each LobbyParticipants object links a User to a specific Lobbies object.
 * It also tracks the participant's readiness status for starting a game.
 */
@Entity
@Table(name = "lobby_participants", uniqueConstraints = @UniqueConstraint(columnNames = {"lobby_id", "user_id"}))
public class LobbyParticipants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "lobby_id")
    private Lobbies lobby;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private boolean isReady = false;

//    @Column(name = "disconnected_at")
//    private Instant disconnectedAt;
//
//    @Column(name = "connected")
//    private boolean connected = true;

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    public LobbyParticipants() {}

    public LobbyParticipants(Lobbies lobby, User user) {
        this.lobby = lobby;
        this.user = user;
    }

    public boolean isOwner() {
        return user.getId().equals(lobby.getOwnerId());
    }

    /** Getters and setters **/
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Lobbies getLobby() { return lobby; }
    public void setLobby() { this.lobby = lobby; }
    public User getUser() { return user; }
    public void setUser() { this.user = user; }
    public boolean isReady() { return isReady; }
    public void setReady(boolean ready) { this.isReady = ready; }
//    public Instant getDisconnectedAt() { return disconnectedAt; }
//    public void setDisconnectedAt(Instant disconnectedAt) { this.disconnectedAt = disconnectedAt; }
//    public boolean isConnected() { return connected; }
//    public void setConnected(boolean connected) { this.connected = connected; }
}
