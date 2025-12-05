package com.mimicry.LobbyParticipants;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.User.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Represents a participant (player) currently associated with a specific lobby.
 *
 * <p>This entity maps to the {@code lobby_participants} table in the database
 * and stores the relationship between a {@link User} and a {@link Lobbies} entity,
 * along with metadata such as ready state, character selection, and join time.</p>
 *
 * <p>Each row corresponds to a single player who has joined a lobby.</p>
 *
 * Usage Example:
 * LobbyParticipants participant = new LobbyParticipants(lobby, user);
 * participant.setCharacterDecal("Knight"); (FOR LATER IMPLEMENTATION)
 * participant.setReady(true);
 * lobbyParticipantsRepository.save(participant);
 *
 * Author: Abby Taylor
 * Date: 10/03/2025
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "lobby_participants")
@Data
@NoArgsConstructor
public class LobbyParticipants {

    /** The unique identifier for this participant record. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The lobby that this participant belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    @JsonIgnore
    private Lobbies lobby;

    /** The user (player) associated with this record. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Indicates whether the player has marked themselves as ready. */
    @Column(name = "is_ready", nullable = false)
    private boolean isReady = false;

    /** The selected character decal or identifier for the player. */
    @Column(name = "character_decal")
    private String characterDecal;

    /** Timestamp of when the player joined the lobby. */
    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    /**
     * Creates a new participant for the given lobby and user.
     *
     * @param lobby The lobby the user is joining.
     * @param user The user joining the lobby.
     */
    public LobbyParticipants(Lobbies lobby, User user) {
        this.lobby = lobby;
        this.user = user;
        this.isReady = false;
        this.joinedAt = LocalDateTime.now();
    }
}
