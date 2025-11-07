package com.mimicry.Lobbies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Author: Abby Taylor
 * Date: 10/03/2025
 *
 * LobbiesRepository extends a Jpa application to connect to our remote mySQL database. This repository contains
 * one custom function to help find Lobbies by their given code.  custom
 */
@Repository
public interface LobbiesRepository extends JpaRepository<Lobbies, Long> {

    Optional<Lobbies> findByLobbyCode(int lobbyCode);
    boolean existsByOwnerId(Long ownerId);
    List<Lobbies> findByOwnerId(Long ownerId);

    @Query("SELECT l FROM Lobbies l WHERE l.isPrivate = false AND l.status = 'WAITING'")
    List<Lobbies> findWaitingPublicLobbies();

    List<Lobbies> findByStatus(Lobbies.LobbyStatus status);

    // TEMPORARILY COMMENTED OUT - will handle this logic in service layer
    // @Query("SELECT COUNT(l) > 0 FROM Lobbies l WHERE l.ownerId = :userId OR l.id IN " +
    //     "(SELECT lp.lobby.id FROM com.mimicry.LobbyParticipants.LobbyParticipants lp WHERE lp.user.id = :userId)")
    // boolean isUserInAnyLobby(@Param("userId") Long userId);
}