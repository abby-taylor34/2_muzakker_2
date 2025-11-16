package com.mimicry.Lobbies;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Author: Anna Hlusak
 * Date: 10/03/2025
 *
 * LobbiesRepository provides database access and query operations
 * for {@link Lobbies} entities. It extends Spring Data JPA’s
 * {@link JpaRepository}, allowing for standard CRUD functionality and
 * several custom queries related to lobby ownership, visibility, and status.
 *
 * All data managed by this repository corresponds to the <b>Lobbies</b>
 * table in the connected MySQL database.
 */
@Repository
public interface LobbiesRepository extends JpaRepository<Lobbies, Long> {

    /**
     * Retrieves a lobby using its unique lobby code.
     *
     * @param lobbyCode The numeric code assigned to the lobby.
     * @return An {@link Optional} containing the {@link Lobbies} entity if found,
     *         or an empty optional otherwise.
     */
    Optional<Lobbies> findByLobbyCode(int lobbyCode);

    /**
     * Checks if a user already owns a lobby.
     *
     * @param ownerId The ID of the user to check.
     * @return {@code true} if the user owns a lobby; {@code false} otherwise.
     */
    boolean existsByOwnerId(Long ownerId);

    /**
     * Retrieves all lobbies created by a specific owner.
     *
     * @param ownerId The ID of the lobby owner.
     * @return A list of {@link Lobbies} owned by the specified user.
     */
    Optional<Lobbies> findByOwnerId(Long ownerId);

    /**
     * Retrieves all public lobbies currently in the WAITING state.
     * This is primarily used for the public lobby browser on the frontend.
     *
     * @return A list of {@link Lobbies} that are public and waiting for players.
     */
    @Query("SELECT l FROM Lobbies l WHERE l.isPrivate = false AND l.status = 'WAITING'")
    List<Lobbies> findWaitingPublicLobbies();

    /**
     * Finds all lobbies by a specific status (e.g., WAITING, IN_GAME, CLOSED).
     *
     * @param status The {@link Lobbies.LobbyStatus} to filter by.
     * @return A list of {@link Lobbies} matching the provided status.
     */
    List<Lobbies> findByStatus(Lobbies.LobbyStatus status);

    /**
     * Counts the number of participants currently in a specific lobby.
     *
     * @param lobbyId the ID of the lobby to count participants for
     * @return the number of players currently in that lobby
     */
    @Query("SELECT COUNT(lp) FROM LobbyParticipants lp WHERE lp.lobby.id = :lobbyId")
    long countByLobbyId(Long lobbyId);

    @Modifying
    @Transactional
    @Query("DELETE FROM LobbyParticipants lp WHERE lp.lobby.id = :lobbyId AND lp.user.id = :userId")
    void deleteByLobbyIdAndUserId(@Param("lobbyId") Long lobbyId, @Param("userId") Long userId);

    /**
     * [Optional Future Method] Determines whether a user is currently
     * participating in or owns any lobby.
     *
     * This method is currently commented out, as the logic is handled
     * within the service layer instead of directly in the repository.
     */
    // @Query("SELECT COUNT(l) > 0 FROM Lobbies l WHERE l.ownerId = :userId OR l.id IN " +
    //     "(SELECT lp.lobby.id FROM com.mimicry.LobbyParticipants.LobbyParticipants lp WHERE lp.user.id = :userId)")
    // boolean isUserInAnyLobby(@Param("userId") Long userId);
}

