package com.mimicry.Game.Domain;

import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.Lobbies.LobbiesDTOs;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Interface representing the active game status and behaviors
 * in a multiplayer game session.
 *
 * Author: Anna Hlusak
 */
public interface GameSession {
    void checkInteractions(Long userId, LobbiesDTOs.Position position);
    Long getMainChestFinder();
    boolean isMainChestFound();
    void initializeGame(List<LobbyParticipants> lobbyParticipants);
    void updatePlayerPosition(Long userId, LobbiesDTOs.Position position, String direction);
    Chest getChest(String chestId);
    boolean isInRange(Long playerId, String targetId, float range);
    List<GameParticipants> findPlayersInRange(Long attackerId, float range);
    Map<String, Object> getGameStateDTO();
}