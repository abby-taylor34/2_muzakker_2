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

    /**
     * Retrieves all participants currently in a specific lobby.
     *
     * @param lobbyId the ID of the lobby
     * @return a list of {@link LobbyParticipants} in the given lobby
     */
    List<LobbyParticipants> findByLobbyId(Long lobbyId);

    /**
     * Finds a single participant in a lobby by both lobby ID and user ID.
     *
     * @param lobbyId the ID of the lobby
     * @param userId  the ID of the user
     * @return an {@link Optional} containing the participant if found, otherwise empty
     */
    Optional<LobbyParticipants> findByLobbyIdAndUserId(Long lobbyId, Long userId);

    /**
     * Checks whether a specific user is already part of a given lobby.
     *
     * @param lobbyId the ID of the lobby
     * @param userId  the ID of the user
     * @return {@code true} if the participant exists, otherwise {@code false}
     */
    boolean existsByLobbyIdAndUserId(Long lobbyId, Long userId);

    /**
     * Counts how many participants in a given lobby have a specific readiness status.
     *
     * @param lobbyId the ID of the lobby
     * @param ready   {@code true} to count ready players, {@code false} for unready players
     * @return the number of participants matching the given readiness status
     */
    long countByLobbyIdAndIsReady(Long lobbyId, boolean ready);

    /**
     * Removes a participant from a specific lobby by user ID.
     *
     * @param lobbyId the ID of the lobby
     * @param userId  the ID of the user to remove
     */
    void deleteByLobbyIdAndUserId(Long lobbyId, Long userId);

}
