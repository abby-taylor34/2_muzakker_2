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
    //helps find Lobbies by their inputted code in Lobbies.java
    Optional<Lobbies> findByLobbyCode(int lobbyCode);
    //helps make sure that owner's can't own more than one Lobbies object
    boolean existsByOwnerId(Long ownerId);
    //helps find lobbies by their singular owner for deleting
    Optional<Lobbies> findByOwnerId(Long ownerId);
    List<Lobbies> findByIsPrivateAndStatus(boolean isPrivate, Lobbies.LobbyStatus status);

}
