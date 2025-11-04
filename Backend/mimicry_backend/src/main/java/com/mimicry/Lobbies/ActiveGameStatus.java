package com.mimicry.Lobbies;

import com.mimicry.GameParticipants.GameParticipants;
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
public interface ActiveGameStatus {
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

/**
 * Represents the state of an active game session,
 * including players, chests, and monsters.
 */
@Data
class ActiveGameState implements ActiveGameStatus {
    private Long gameId;
    private Map<Long, PlayerState> playerStates = new ConcurrentHashMap<>();
    private Map<String, Chest> chests = new ConcurrentHashMap<>();
    private Map<String, Monster> monsters = new ConcurrentHashMap<>();
    private String mainChestId;
    private boolean gameEnded = false;

    public ActiveGameState(Long gameId) {
        this.gameId = gameId;
    }

    /**
     * Initializes the game with the provided participants,
     * placing them at spawn points and generating chests and monsters.
     *
     * @param participants the participants in the lobby
     *
     *                     THESE COORDINATES ARE PLACEHOLDERS UNTIL COLE PROVIDES MORE INFO ON THE GAME ENGINE
     */
    @Override
    public void initializeGame(List<LobbyParticipants> participants) {
        LobbiesDTOs.Position[] spawnPoints = {
                new LobbiesDTOs.Position(2, 2), new LobbiesDTOs.Position(18, 2),
                new LobbiesDTOs.Position(2, 18), new LobbiesDTOs.Position(18, 18)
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

    /**
     * Generates the chests for the game:
     * - One main chest placed at a fixed position.
     * - Several small chests placed at random positions.
     * Each chest is assigned a unique ID and stored in the `chests` map.
     *
     *                      NOTE: DO WE WANT TO MAKE IT SPAWN IN AFTER A CERTAIN AMT OF TIME?
     */
    private void generateChests() {
        // Main chest
        Chest mainChest = new Chest();
        mainChest.setId("main_" + System.currentTimeMillis());
        mainChest.setType(Chest.ChestType.MAIN);
        mainChest.setPosition(new LobbiesDTOs.Position(10, 10));
        chests.put(mainChest.getId(), mainChest);
        mainChestId = mainChest.getId();

        // Small chests
        java.util.Random random = new java.util.Random();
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

    /**
     * Generates a set of monsters for the game and places them at random positions.
     * Each monster is initialized with a unique ID, full health, and a fixed XP reward.
     * The generated monsters are stored in the `monsters` map of the game state.
     *
     *                     THESE COORDINATES ARE PLACEHOLDERS UNTIL COLE PROVIDES MORE INFO ON THE GAME ENGINE
     */
    private void generateMonsters() {
        java.util.Random random = new java.util.Random();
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

    /**
     * Updates the position and direction of a player.
     *
     * @param userId
     * @param position
     * @param direction
     */
    @Override
    public void updatePlayerPosition(Long userId, LobbiesDTOs.Position position, String direction) {
        PlayerState state = playerStates.get(userId);
        if (state != null) {
            state.setPosition(position);
            state.setDirection(direction);
        }
    }

    /**
     * Finds players within a specified range of the given player.
     *
     * @param attackerId the ID of the player
     * @param range      the range to search within
     * @return a list of GameParticipants in range
     */
    @Override
    public List<GameParticipants> findPlayersInRange(Long attackerId, float range) {
        PlayerState attacker = playerStates.get(attackerId);
        if (attacker == null) return List.of();

        // This is a placeholder - in real implementation, we'd return actual GameParticipants
        return List.of();
    }

    /**
     * Checks if a target object is within a given range of a player.
     *
     * @param playerId the player checking the range
     * @param targetId the target object ID
     * @param range    the range distance
     * @return true if in range, false otherwise
     */
    @Override
    public boolean isInRange(Long playerId, String targetId, float range) {
        PlayerState player = playerStates.get(playerId);
        if (player == null) return false;

        LobbiesDTOs.Position targetPos = null;
        if (chests.containsKey(targetId)) {
            targetPos = chests.get(targetId).getPosition();
        } else if (monsters.containsKey(targetId)) {
            targetPos = monsters.get(targetId).getPosition();
        }

        return targetPos != null && isInRange(player.getPosition(), targetPos, range);
    }

    /**
     * Helper function for the public isInRange Function.
     * @param pos1
     * @param pos2
     * @param range
     * @return
     */
    private boolean isInRange(LobbiesDTOs.Position pos1, LobbiesDTOs.Position pos2, float range) {
        float dx = pos1.getX() - pos2.getX();
        float dy = pos1.getY() - pos2.getY();
        return Math.sqrt(dx * dx + dy * dy) <= range;
    }

    /**
     * Checks interactions for a player at a given position.
     *
     * @param userId   the ID of the player
     * @param position the player's position
     */
    @Override
    public void checkInteractions(Long userId, LobbiesDTOs.Position position) {
        // Implementation for interaction checking
    }

    /**
     * Retrieves a chest by its ID.
     *
     * @param chestId the chest ID
     * @return the Chest object
     */
    @Override
    public Chest getChest(String chestId) {
        return chests.get(chestId);
    }

    /**
     * Checks if the main chest has been opened.
     *
     * @return true if opened, false otherwise
     */
    @Override
    public boolean isMainChestFound() {
        Chest mainChest = chests.get(mainChestId);
        return mainChest != null && mainChest.isOpened();
    }

    /**
     * Retrieves the user ID of the player who opened the main chest.
     *
     * @return the main chest finder ID
     */
    @Override
    public Long getMainChestFinder() {
        // Implementation to find who opened the main chest
        return null;
    }

    /**
     * Converts the current game state to a map DTO.
     *
     * @return a map representing the game state
     */
    @Override
    public Map<String, Object> getGameStateDTO() {
        List<Map<String, Object>> playerDTOs = playerStates.values().stream()
                .map(state -> Map.of(
                        "userId", state.getUserId(),
                        "position", state.getPosition(),
                        "direction", state.getDirection(),
                        "alive", state.isAlive()
                ))
                .toList();

        List<Map<String, Object>> chestDTOs = chests.values().stream()
                .map(chest -> Map.of(
                        "id", chest.getId(),
                        "position", chest.getPosition(),
                        "type", chest.getType(),
                        "opened", chest.isOpened()
                ))
                .toList();

        return Map.of(
                "gameId", gameId,
                "players", playerDTOs,
                "chests", chestDTOs,
                "mainChestId", mainChestId
        );
    }
}

/**
 * Represents the state of a player in the game,
 * including position, direction, health, and alive status.
 */
@Data
class PlayerState {
    private Long userId;
    private LobbiesDTOs.Position position;
    private String direction;
    private boolean alive;
    private int health = 100;
}

/**
 * Represents a chest in the game.
 */
@Data
class Chest {
    private String id;
    private LobbiesDTOs.Position position;
    private ChestType type;
    private boolean opened = false;

    /**
     * The type of chest - small or main.
     */
    enum ChestType {
        SMALL, MAIN
    }
}

/**
 * Represents a monster in the game.
 */
@Data
class Monster {
    private String id;
    private LobbiesDTOs.Position position;
    private int health;
    private int xpReward;
}