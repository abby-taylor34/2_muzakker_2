package com.mimicry.Lobbies;

import org.springframework.data.jpa.repository.JpaRepository;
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
    /**
     * Finds a lobby by its unique lobby code.
     *
     * @param lobbyCode the code assigned to the lobby
     * @return an {@link Optional} containing the found {@link Lobbies} if present
     */
    Optional<Lobbies> findByLobbyCode(int lobbyCode);

    /**
     * Checks whether a lobby exists for a given owner.
     * Prevents users from owning multiple lobbies simultaneously.
     *
     * @param ownerId the ID of the lobby owner
     * @return {@code true} if the owner already has a lobby; {@code false} otherwise
     */
    boolean existsByOwnerId(Long ownerId);

    /**
     * Finds a lobby associated with a specific owner.
     *
     * @param ownerId the ID of the lobby owner
     * @return an {@link Optional} containing the {@link Lobbies} if found
     */
    Optional<Lobbies> findByOwnerId(Long ownerId);

    /**
     * Finds lobbies based on their privacy setting and current status.
     *
     * @param isPrivate whether the lobby is private or public
     * @param status    the current {@link Lobbies.LobbyStatus} of the lobby
     * @return a list of matching {@link Lobbies}
     */
    List<Lobbies> findByIsPrivateAndStatus(boolean isPrivate, Lobbies.LobbyStatus status);
}
