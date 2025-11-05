package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.User.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Represents a participant (player) in a lobby.
 *
 * Each {@code LobbyParticipants} instance establishes a relationship between a {@link User}
 * and a {@link Lobbies} entity. It keeps track of the participant’s readiness status
 * and the time they joined the lobby.
 *
 * This entity enforces a unique constraint on the combination of {@code lobby_id}
 * and {@code user_id} to ensure a user cannot join the same lobby more than once.
 *
 * Author: Anna Hlusak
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

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    public LobbyParticipants() {}

    /**
     * Constructs a new {@code LobbyParticipants} instance linking a user to a specific lobby.
     *
     * @param lobby the lobby the participant is joining
     * @param user the user joining the lobby
     */
    public LobbyParticipants(Lobbies lobby, User user) {
        this.lobby = lobby;
        this.user = user;
    }

    /**
     * Checks whether this participant is the owner of the lobby.
     *
     * @return {@code true} if the user is the lobby owner, otherwise {@code false}
     */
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

}
