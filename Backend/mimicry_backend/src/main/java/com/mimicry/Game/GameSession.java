package com.mimicry.Game;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents an in-memory, real-time session of an active {@link Game}.
 *
 * This class maintains the dynamic runtime state of a game,
 * including players, monsters, chests, and the overall phase of the match.
 * GameSessions are created and managed by {@link GameManager} and are not
 * persisted directly — instead, they synchronize key data back to the
 * persistent {@link Game} entity as needed.
 *
 * GameSessions handle core gameplay logic such as:
 *     Player movement and actions=
 *     Monster spawning and combat
 *     Chest interactions
 *     Tick-based updates for real-time synchronization
 */
@Slf4j
@Data
public class GameSession {

    /** The persistent game entity this session is based on. */
    private Game game;

    /** A map of players currently active in this session, keyed by user ID. */
    private Map<Long, Player> players = new ConcurrentHashMap<>();

    /** A map of all chests currently spawned in the game. */
    private Map<String, Chest> chests = new ConcurrentHashMap<>();

    /** A map of all monsters currently spawned in the game. */
    private Map<String, Monster> monsters = new ConcurrentHashMap<>();

    /** The current phase of the game (WAITING, ACTIVE, or ENDED). */
    private GamePhase phase = GamePhase.WAITING;

    /** Internal tick counter for timing and synchronization logic. */
    private int tickCount = 0;

    /** Tracks when the game ended **/
    private long endedAt = 0;

    // ------------------------------------------------------------------------
    // Inner Types
    // ------------------------------------------------------------------------

    /**
     * Represents a player participating in the game session.
     */
    @Data
    public static class Player {
        private Long id;
        private String username;
        private Position position;
        private int direction = 2;
        private int hp = 100;
        private int xp = 0;
        private boolean alive = true;
        private transient long lastAttackTime;

        /**
         * Determines if the player is allowed to attack again,
         * enforcing a cooldown of one second between attacks.
         *
         * @return true if the player can attack, false otherwise
         */
        public boolean canAttack() {
            return System.currentTimeMillis() - lastAttackTime > 1000;
        }

        /**
         * Converts this player’s state to a map for WebSocket broadcasting.
         *
         * @return a map representation of the player
         */
        public Map<String, Object> toMap() {
            return Map.of(
                    "id", id, "username", username,
                    "position", Map.of("x", position.x, "y", position.y),
                    "hp", hp, "xp", xp, "alive", alive
            );
        }
    }

    /**
     * Represents a collectible chest within the game world.
     */
    @Data
    public static class Chest {
        private String id;
        private Position position;
        private boolean opened = false;
        private boolean mainChest = false;
    }

    /**
     * Represents a monster entity that can be attacked by players.
     */
    @Data
    public static class Monster {
        private String id;
        private Position position;
        private int health = 100;
        private int xpReward = 25;
    }

    /**
     * Represents a position (x, y) in the game world.
     */
    public record Position(float x, float y) {}

    /**
     * Enum representing the current phase of a game session.
     */
    public enum GamePhase { WAITING, ACTIVE, ENDED }

    // ------------------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------------------

    private GameSessionService sessionService;

    /**
     * Constructs a new game session for the given {@link Game} and lobby participants.
     * Automatically initializes players, chests, and monsters for the session.
     *
     * @param game the persistent game entity
     * @param lobbyPlayers the players participating in the session
     */

    public GameSession(Game game, List<LobbyParticipants> lobbyPlayers,
                       GameSessionService sessionService) {
        this.game = game;
        this.sessionService = sessionService;
        initializePlayers(lobbyPlayers);
        generateChests();
        generateMonsters();
    }

    // ------------------------------------------------------------------------
    // Initialization Methods
    // ------------------------------------------------------------------------

    /**
     * Initializes player instances based on the provided lobby participants.
     * Assigns spawn positions to each player.
     *
     * @param lobbyPlayers the list of players in the lobby
     */
    private void initializePlayers(List<LobbyParticipants> lobbyPlayers) {
        Position[] spawns = {
                new Position(2, 2), new Position(18, 2),
                new Position(2, 18), new Position(18, 18)
        };

        for (int i = 0; i < lobbyPlayers.size(); i++) {
            var lp = lobbyPlayers.get(i);
            Player player = new Player();
            player.id = lp.getUser().getId();
            player.username = lp.getUser().getUsername();
            player.position = spawns[i % spawns.length];
            players.put(player.id, player);
        }
    }

    /**
     * Generates a main chest and several smaller chests throughout the map.
     */
    private void generateChests() {
        Chest main = new Chest();
        main.id = "main_" + game.getGameId();
        main.position = new Position(10, 10);
        main.mainChest = true;
        chests.put(main.id, main);

        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            Chest chest = new Chest();
            chest.id = "chest_" + game.getGameId() + "_" + i;
            chest.position = new Position(rand.nextFloat() * 18 + 1, rand.nextFloat() * 18 + 1);
            chests.put(chest.id, chest);
        }
    }

    /**
     * Randomly generates a group of monsters in the game world.
     */
    private void generateMonsters() {
        Random rand = new Random();
        for (int i = 0; i < 8; i++) {
            Monster monster = new Monster();
            monster.id = "monster_" + game.getGameId() + "_" + i;
            monster.position = new Position(rand.nextFloat() * 15 + 2.5f, rand.nextFloat() * 15 + 2.5f);
            monsters.put(monster.id, monster);
        }
    }

    // ------------------------------------------------------------------------
    // Game Logic
    // ------------------------------------------------------------------------

    /**
     * Updates a player's position and facing direction.
     *
     * @param playerId the player’s unique ID
     * @param pos the new position
     * @param direction the direction the player is facing
     */
    public void updatePlayerPosition(Long playerId, Position pos, int direction) {
        Player player = players.get(playerId);
        if (player != null && player.alive) {
            player.position = pos;
            player.direction = direction;
        }
    }

    /**
     * Handles a player attacking a monster.
     *
     * @param playerId the ID of the attacking player
     * @param monsterId the ID of the monster being attacked
     */
    public void handleAttack(Long playerId, String monsterId) {
        Player player = players.get(playerId);
        Monster monster = monsters.get(monsterId);

        if (player == null || !player.alive || monster == null || monster.health <= 0) return;
        if (!player.canAttack()) return;
        if (distance(player.position, monster.position) > 2f) return;

        player.lastAttackTime = System.currentTimeMillis();
        int damage = 30;
        monster.health = Math.max(0, monster.health - damage);

        if (monster.health == 0) {
            player.xp += monster.xpReward;
            sessionService.recordMonsterKill(game.getGameId(), playerId, monster.xpReward);
            broadcastGameEvent(Map.of(
                    "type", "monster_killed", "playerId", playerId,
                    "monsterId", monsterId, "xp", monster.xpReward
            ));
        } else {
            broadcastGameEvent(Map.of(
                    "type", "monster_damaged", "playerId", playerId,
                    "monsterId", monsterId, "damage", damage, "health", monster.health
            ));
        }
    }

    /**
     * Handles a player opening a chest, granting XP and broadcasting the event.
     *
     * @param playerId the ID of the player opening the chest
     * @param chestId the ID of the chest being opened
     */
    public void handleChestOpen(Long playerId, String chestId) {
        Player player = players.get(playerId);
        Chest chest = chests.get(chestId);

        if (player == null || !player.alive || chest == null || chest.opened) return;
        if (distance(player.position, chest.position) > 2f) return;

        chest.opened = true;
        int xp = chest.mainChest ? 100 : 25;
        player.xp += xp;

        sessionService.recordChestOpen(game.getGameId(), playerId, chest.mainChest, xp);

        broadcastGameEvent(Map.of(
                "type", "chest_opened", "playerId", playerId,
                "chestId", chestId, "xp", xp, "mainChest", chest.mainChest
        ));
    }

    /**
     * Performs one tick update, broadcasting player states and checking end conditions.
     * Called automatically by {@link GameManager#gameTick()}.
     */
    public void tick() {
        if (phase != GamePhase.ACTIVE) return;
        tickCount++;

        broadcastGameEvent(Map.of(
                "type", "tick_update",
                "tick", tickCount,
                "players", players.values().stream().map(Player::toMap).toList()
        ));

        if (tickCount >= 3000) {
            endGame();
        }
    }

    /**
     * Starts the game session and sets its phase to ACTIVE.
     * Broadcasts a {@code "game_started"} event.
     */
    public void startGame() {
        phase = GamePhase.ACTIVE;
        game.startGame();
        broadcastGameEvent(Map.of("type", "game_started"));
    }

    /**
     * Ends the current game session, determines the winner based on XP,
     * and broadcasts a {@code "game_ended"} event.
     */
    public void endGame() {
        phase = GamePhase.ENDED;
        endedAt = System.currentTimeMillis();

        List<Player> rankedPlayers = players.values().stream()
                .sorted(Comparator.comparingInt((Player p) -> p.xp).reversed())
                .toList();

        sessionService.finalizeGame(game.getGameId(), rankedPlayers, tickCount);

        broadcastGameEvent(Map.of(
                "type", "game_ended",
                "winnerId", rankedPlayers.isEmpty() ? null : rankedPlayers.get(0).getId(),
                "finalScores", rankedPlayers.stream()
                        .map(p -> Map.of("playerId", p.id,
                                "username", p.username, "xp", p.xp,
                                "position", rankedPlayers.indexOf(p) + 1))
                        .toList()
        ));

        GameManager.archiveGame(game.getGameId());
    }

    // ------------------------------------------------------------------------
    // Utility
    // ------------------------------------------------------------------------

    /**
     * Calculates the distance between two positions.
     *
     * @param a the first position
     * @param b the second position
     * @return the Euclidean distance between the two points
     */
    private float distance(Position a, Position b) {
        float dx = a.x - b.x;
        float dy = a.y - b.y;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Sends a real-time game event to all connected WebSocket clients.
     *
     * @param event the event payload to broadcast
     */
    private void broadcastGameEvent(Map<String, Object> event) {
        GameManager.broadcastToGame(game.getGameId(), event);
    }
}