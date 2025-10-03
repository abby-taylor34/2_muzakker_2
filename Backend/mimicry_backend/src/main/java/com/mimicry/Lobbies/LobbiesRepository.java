package com.mimicry.Lobbies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LobbiesRepository extends JpaRepository<Lobbies, Long> {
    Lobbies findByLobbyCode(int lobbyCode);
    List<Lobbies> findByOwnerId(Long ownerId);           // all lobbies owned by a user
    List<Lobbies> findByOwnerIdAndIsPrivateTrue(Long ownerId); // all private lobbies owned by a user

}
