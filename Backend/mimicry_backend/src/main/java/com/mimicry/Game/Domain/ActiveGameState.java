package com.mimicry.Game.Domain;

import com.mimicry.Game.Domain.Entities.Chest;
import com.mimicry.Game.Domain.Entities.Monster;
import com.mimicry.Lobbies.LobbiesDTOs.Position;
import lombok.EqualsAndHashCode;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents the runtime state of an active game session,
 * including players, chests, and monsters.
 *
 * Author: Anna Hlusak
 */
@EqualsAndHashCode(callSuper = true)
public class ActiveGameState extends GameSession {

    private final Map<Long, PlayerSessionData> players = new ConcurrentHashMap<>();
    private final Map<String, Chest> chests = new ConcurrentHashMap<>();
    private final Map<String, Monster> monsters = new ConcurrentHashMap<>();
    private String mainChestId;

    public ActiveGameState(Long gameId, int roundDurationSeconds) {
        super(gameId, roundDurationSeconds);
    }

    @Override
    public void initializeGame(List<PlayerSessionData> participants) {
        Position[] spawnPoints = {
                new Position(2, 2),
                new Position(18, 2),
                new Position(2, 18),
                new Position(18, 18)
        };

        for (int i = 0; i < participants.size(); i++) {
            PlayerSessionData player = participants.get(i);
            player.setPosition(spawnPoints[i % spawnPoints.length]);
            player.setDirection(2);
            players.put(player.getPlayerId(), player);
        }

        generateChests();
        generateMonsters();
    }

    private void generateChests() {
        Chest mainChest = new Chest();
        mainChest.setId("main_" + System.currentTimeMillis());
        mainChest.setType(Chest.ChestType.MAIN);
        mainChest.setPosition(new Position(10, 10));
        chests.put(mainChest.getId(), mainChest);
        mainChestId = mainChest.getId();

        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            Chest smallChest = new Chest();
            smallChest.setId("small_" + System.currentTimeMillis() + "_" + i);
            smallChest.setType(Chest.ChestType.SMALL);
            smallChest.setPosition(new Position(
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
            monster.setPosition(new Position(
                    random.nextFloat() * 15 + 2.5f,
                    random.nextFloat() * 15 + 2.5f
            ));
            monster.setHealth(100);
            monster.setXpReward(25);
            monsters.put(monster.getId(), monster);
        }
    }

    @Override
    public void updatePlayerPosition(Long userId, Position position, int direction) {
        PlayerSessionData player = players.get(userId);
        if (player != null) {
            player.setPosition(position);
            player.setDirection(direction);
        }
    }

    @Override
    public boolean isInRange(Long playerId, String targetId, float range) {
        PlayerSessionData player = players.get(playerId);
        if (player == null) return false;

        Position targetPos = null;
        if (chests.containsKey(targetId)) targetPos = chests.get(targetId).getPosition();
        else if (monsters.containsKey(targetId)) targetPos = monsters.get(targetId).getPosition();

        if (targetPos == null) return false;

        return isInRange(player.getPosition(), targetPos, range);
    }

    private boolean isInRange(Position p1, Position p2, float range) {
        float dx = p1.getX() - p2.getX();
        float dy = p1.getY() - p2.getY();
        return Math.sqrt(dx * dx + dy * dy) <= range;
    }

    @Override
    public List<PlayerSessionData> findPlayersInRange(Long attackerId, float range) {
        PlayerSessionData attacker = players.get(attackerId);
        if (attacker == null) return List.of();

        List<PlayerSessionData> inRange = new ArrayList<>();
        for (PlayerSessionData target : players.values()) {
            if (!target.getPlayerId().equals(attackerId) &&
                    isInRange(attacker.getPosition(), target.getPosition(), range)) {
                inRange.add(target);
            }
        }
        return inRange;
    }

    @Override
    public void checkInteractions(Long userId, Position position) {
        // TODO: Implement interaction logic with chests or monsters | for DEMO 4
    }

    @Override
    public GameEntity getEntity(String entityId) {
        if (chests.containsKey(entityId)) return chests.get(entityId);
        if (monsters.containsKey(entityId)) return monsters.get(entityId);
        return null;
    }

    @Override
    public boolean isMainChestFound() {
        Chest main = chests.get(mainChestId);
        return main != null && main.isOpened();
    }

    @Override
    public Long getMainChestFinder() {
        // TODO: Implement player tracking for main chest | for DEMO 4
        return null;
    }

    @Override
    public Map<String, Object> getGameStateDTO() {
        return Map.of(
                "gameId", gameId,
                "players", players.values(),
                "chests", chests.values(),
                "monsters", monsters.values(),
                "mainChestId", mainChestId
        );
    }
}
