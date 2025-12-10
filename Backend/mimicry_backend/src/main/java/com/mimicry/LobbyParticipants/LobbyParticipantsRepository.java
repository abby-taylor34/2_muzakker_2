package com.mimicry.LobbyParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Author: Anna Hlusak
 * Date: 10/03/2025
 *
 * LobbyParticipantsRepository provides data access methods for managing
 * relationships between users and lobbies within the system. It extends
 * {@link JpaRepository} to offer basic CRUD functionality and defines several
 * custom queries for retrieving participants by lobby or user.
 *
 * This repository plays a key role in synchronizing lobby membership,
 * readiness, and other participant states with the MySQL database.
 */
@Repository
public interface LobbyParticipantsRepository extends JpaRepository<LobbyParticipants, Long> {

    /**
     * Checks if a user currently exists in any lobby.
     *
     * @param userId The unique ID of the user.
     * @return {@code true} if the user is part of any lobby, otherwise {@code false}.
     */
    boolean existsByUserId(Long userId);

    /**
     * Retrieves all participant entries associated with a specific user.
     *
     * @param userId The user's unique identifier.
     * @return A list of {@link LobbyParticipants} representing the user's lobby memberships.
     */
    List<LobbyParticipants> findByUserId(Long userId);

    /**
     * Retrieves all participants belonging to a specific lobby.
     *
     * @param lobbyId The lobby's unique identifier.
     * @return A list of {@link LobbyParticipants} currently in the lobby.
     */
    List<LobbyParticipants> findByLobbyId(Long lobbyId);

    /**
     * Finds a specific participant in a lobby by their lobby ID and user ID.
     *
     * @param lobbyId The lobby’s unique ID.
     * @param userId The user’s unique ID.
     * @return An {@link Optional} containing the {@link LobbyParticipants} entry if found.
     */
    Optional<LobbyParticipants> findByLobbyIdAndUserId(Long lobbyId, Long userId);

    /**
     * Checks whether a specific user is currently a member of a given lobby.
     *
     * @param lobbyId The lobby’s unique ID.
     * @param userId The user’s unique ID.
     * @return {@code true} if the user is in the specified lobby, otherwise {@code false}.
     */
    boolean existsByLobbyIdAndUserId(Long lobbyId, Long userId);

    /**
     * Counts how many participants are currently in a given lobby.
     *
     * @param lobbyId The lobby’s unique ID.
     * @return The total number of participants in the lobby.
     */
    long countByLobbyId(Long lobbyId);

    /**
     * Deletes a participant record by lobby ID and user ID.
     *
     * @param lobbyId The lobby’s unique ID.
     * @param userId The user’s unique ID.
     */
    void deleteByLobbyIdAndUserId(Long lobbyId, Long userId);

    /**
     * Counts the number of participants in a lobby who have marked themselves as ready.
     *
     * @param lobbyId The lobby’s unique ID.
     * @return The count of ready players in the specified lobby.
     */
    @Query("SELECT COUNT(lp) FROM LobbyParticipants lp WHERE lp.lobby.id = :lobbyId AND lp.isReady = true")
    long countReadyPlayers(@Param("lobbyId") Long lobbyId);

    /**
     * Finds list of participants by lobby id with user.
     *
     * @param lobbyId
     * @return
     */
    @Query("SELECT lp FROM LobbyParticipants lp JOIN FETCH lp.user WHERE lp.lobby.id = :lobbyId")
    List<LobbyParticipants> findByLobbyIdWithUser(@Param("lobbyId") Long lobbyId);

    boolean existsByLobbyLobbyCodeAndUserId(int lobbyCode, Long ownerId);
}
