package com.mimicry.LobbyParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LobbyParticipantsRepository extends JpaRepository<LobbyParticipants, Long> {
    boolean existsByUserId(Long userId);
    List<LobbyParticipants> findByUserId(Long userId);
    List<LobbyParticipants> findByLobbyId(Long lobbyId);
    Optional<LobbyParticipants> findByLobbyIdAndUserId(Long lobbyId, Long userId);
    boolean existsByLobbyIdAndUserId(Long lobbyId, Long userId);
    long countByLobbyId(Long lobbyId);
    void deleteByLobbyIdAndUserId(Long lobbyId, Long userId);

    @Query("SELECT COUNT(lp) FROM LobbyParticipants lp WHERE lp.lobby.id = :lobbyId AND lp.isReady = true")
    long countReadyPlayers(@Param("lobbyId") Long lobbyId);
}