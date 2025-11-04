package com.mimicry.Game.Domain;

import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.Lobbies.LobbiesDTOs;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import lombok.Data;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents the runtime state of an active game session,
 * including player positions, chests, and monsters.
 *
 * Author: Anna Hlusak
 */
@Data
public class ActiveGameState implements GameSession {

    private Long gameId;
    private final Map<Long, PlayerState> playerStates = new ConcurrentHashMap<>();
    private final Map<String, Chest> chests = new ConcurrentHashMap<>();
    private final Map<String, Monster> monsters = new ConcurrentHashMap<>();
    private String mainChestId;
    private boolean gameEnded = false;

    public ActiveGameState(Long gameId) {
        this.gameId = gameId;
    }

    @Override
    public void initializeGame(List<LobbyParticipants> participants) {
        LobbiesDTOs.Position[] spawnPoints = {
                new LobbiesDTOs.Position(2, 2),
                new LobbiesDTOs.Position(18, 2),
                new LobbiesDTOs.Position(2, 18),
                new LobbiesDTOs.Position(18, 18)
        };

        for (int i = 0; i < participants.size(); i++) {
            PlayerState state = new PlayerState();
            state.setUserId(participants.get(i).getUser().getId());
            state.setPosition(spawnPoints[i % spawnPoints.length]);
            state.setDirection("DOWN");
            state.setAlive(true);
            playerStates.put(state.getUserId(), state);
        }

        generateChests();
        generateMonsters();
    }

    private void generateChests() {
        Chest mainChest = new Chest();
        mainChest.setId("main_" + System.currentTimeMillis());
        mainChest.setType(Chest.ChestType.MAIN);
        mainChest.setPosition(new LobbiesDTOs.Position(10, 10));
        chests.put(mainChest.getId(), mainChest);
        mainChestId = mainChest.getId();

        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            Chest smallChest = new Chest();
            smallChest.setId("small_" + System.currentTimeMillis() + "_" + i);
            smallChest.setType(Chest.ChestType.SMALL);
            smallChest.setPosition(new LobbiesDTOs.Position(
                    random.nextFloat() * 18 + 1,
                    random.nextFloat() * 18 + 1
            ));
            chests.put(smallChest.getId(), smallChest);
        }
    }

    private void generateMonsters() {
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            Monster monster = new Monster();
            monster.setId("monster_" + System.currentTimeMillis() + "_" + i);
            monster.setPosition(new LobbiesDTOs.Position(
                    random.nextFloat() * 15 + 2.5f,
                    random.nextFloat() * 15 + 2.5f
            ));
            monster.setHealth(100);
            monster.setXpReward(25);
            monsters.put(monster.getId(), monster);
        }
    }

    @Override
    public void updatePlayerPosition(Long userId, LobbiesDTOs.Position position, String direction) {
        PlayerState state = playerStates.get(userId);
        if (state != null) {
            state.setPosition(position);
            state.setDirection(direction);
        }
    }

    @Override
    public List<GameParticipants> findPlayersInRange(Long attackerId, float range) {
        // TODO: Implement properly with GameParticipants
        return List.of();
    }

    @Override
    public boolean isInRange(Long playerId, String targetId, float range) {
        PlayerState player = playerStates.get(playerId);
        if (player == null) return false;

        LobbiesDTOs.Position targetPos = null;
        if (chests.containsKey(targetId)) targetPos = chests.get(targetId).getPosition();
        else if (monsters.containsKey(targetId)) targetPos = monsters.get(targetId).getPosition();

        return targetPos != null && isInRange(player.getPosition(), targetPos, range);
    }

    private boolean isInRange(LobbiesDTOs.Position p1, LobbiesDTOs.Position p2, float range) {
        float dx = p1.getX() - p2.getX();
        float dy = p1.getY() - p2.getY();
        return Math.sqrt(dx * dx + dy * dy) <= range;
    }

    @Override
    public void checkInteractions(Long userId, LobbiesDTOs.Position position) {}

    @Override
    public Chest getChest(String chestId) {
        return chests.get(chestId);
    }

    @Override
    public boolean isMainChestFound() {
        Chest main = chests.get(mainChestId);
        return main != null && main.isOpened();
    }

    @Override
    public Long getMainChestFinder() {
        // TODO: implement when player-chest tracking is added
        return null;
    }

    @Override
    public Map<String, Object> getGameStateDTO() {
        return Map.of(
                "gameId", gameId,
                "players", playerStates.values(),
                "chests", chests.values(),
                "mainChestId", mainChestId
        );
    }
}
