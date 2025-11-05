package com.mimicry.LobbyParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Author: Anna Hlusak
 *
 * Repository interface for performing CRUD operations on LobbyParticipants entities. Provides methods
 * to find participants by lobby ID and user ID, check existence, and retrieve all participants in a given lobby.
 */
@Repository
public interface LobbyParticipantsRepository extends JpaRepository<LobbyParticipants, Long> {

    // Find all participants in a lobby
    List<LobbyParticipants> findByLobbyId(Long lobbyId);

    // Find a participant by lobbyId and userId
    Optional<LobbyParticipants> findByLobbyIdAndUserId(Long lobbyId, Long userId);

    // Check if a participant exists
    boolean existsByLobbyIdAndUserId(Long lobbyId, Long userId);

    // Counts by lobby id
    long countByLobbyIdAndIsReady(Long lobbyId, boolean ready);

    // Delete lobby
    void deleteByLobbyIdAndUserId(Long lobbyId, Long userId);

}
