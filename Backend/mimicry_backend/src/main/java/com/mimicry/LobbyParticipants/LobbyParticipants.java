package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.User.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "lobby_participants")
@Data
@NoArgsConstructor
public class LobbyParticipants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private Lobbies lobby;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "is_ready", nullable = false)
    private boolean isReady = false;

    @Column(name = "character_decal")
    private String characterDecal;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    public LobbyParticipants(Lobbies lobby, User user) {
        this.lobby = lobby;
        this.user = user;
        this.isReady = false;
        this.joinedAt = LocalDateTime.now();
    }
}