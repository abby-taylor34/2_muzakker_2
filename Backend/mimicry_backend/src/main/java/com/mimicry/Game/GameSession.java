package com.mimicry.Game;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.Maps.Maps;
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
//    private Map<String, Monster> monsters = new ConcurrentHashMap<>();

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
//    @Data
//    public static class Monster {
//        private String id;
//        private Position position;
//        private int health = 100;
//        private int xpReward = 25;
//    }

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
//        generateMonsters();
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
//    private void generateMonsters() {
//        Random rand = new Random();
//        for (int i = 0; i < 8; i++) {
//            Monster monster = new Monster();
//            monster.id = "monster_" + game.getGameId() + "_" + i;
//            monster.position = new Position(rand.nextFloat() * 15 + 2.5f, rand.nextFloat() * 15 + 2.5f);
//            monsters.put(monster.id, monster);
//        }
//    }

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
     * Handles a player attacking another player using weapon hitbox collision.
     *
     * @param attackerId the ID of the attacking player
     */
    public void handlePlayerAttack(Long attackerId) {
        Player attacker = players.get(attackerId);

        // Validate attacker
        if (attacker == null) return;
        if (!attacker.alive) return;
        if (!attacker.canAttack()) return;

        attacker.lastAttackTime = System.currentTimeMillis();

        // Broadcast swing attempt (visual feedback for all players)
        broadcastGameEvent(Map.of(
                "type", "player_attack",
                "attackerId", attackerId
        ));

        boolean hitSomeone = false;
        Long hitTargetId = null;

        // Get attacker's weapon hitbox based on their position and direction
        Rectangle attackerWeaponHitbox = getWeaponHitbox(attacker);

        // Check all potential targets
        for (Map.Entry<Long, Player> entry : players.entrySet()) {
            Long targetId = entry.getKey();
            Player target = entry.getValue();

            // Skip self and invalid targets
            if (targetId.equals(attackerId) || target == null || !target.alive) {
                continue;
            }

            // Get target's character hitbox
            Rectangle targetHitbox = getPlayerHitbox(target);

            // Check if weapon hitbox intersects with target's character hitbox
            if (rectanglesIntersect(attackerWeaponHitbox, targetHitbox)) {
                hitSomeone = true;
                hitTargetId = targetId;
                int damage = 20;
                target.hp = Math.max(0, target.hp - damage);

                if (target.hp == 0) {
                    // Target killed
                    target.alive = false;
                    attacker.xp += 50;
                    sessionService.recordPlayerKill(game.getGameId(), attackerId, targetId, 50);

                    broadcastGameEvent(Map.of(
                            "type", "player_killed",
                            "attackerId", attackerId,
                            "targetId", targetId,
                            "xp", 50
                    ));
                } else {
                    // Target damaged but alive
                    broadcastGameEvent(Map.of(
                            "type", "player_damaged",
                            "attackerId", attackerId,
                            "targetId", targetId,
                            "damage", damage,
                            "remainingHp", target.hp
                    ));
                }

                // Only hit one player per attack
                break;
            }
        }

        // If no one was hit, broadcast miss event
        if (!hitSomeone) {
            broadcastGameEvent(Map.of(
                    "type", "player_attack_miss",
                    "attackerId", attackerId
            ));
        }
    }

    /**
     * Helper class to represent a rectangle for collision detection.
     */
    private static class Rectangle {
        float left, top, right, bottom;

        Rectangle(float left, float top, float right, float bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }
    }

    /**
     * Gets the weapon hitbox for a player based on their position and facing direction.
     * This mirrors the logic from otherPlayerCharacter.java
     *
     * Direction mapping:
     * 0 = DOWN
     * 1 = UP
     * 2 = LEFT
     * 3 = RIGHT
     *
     * @param player the player wielding the weapon
     * @return the weapon's hitbox rectangle
     */
    private Rectangle getWeaponHitbox(Player player) {
        // Character dimensions based on GameConstants
        // CHARACTER_SIZE = 64 * 8 = 512 pixels (from DEFAULT_SIZE * CHARACTER_SCALE_MULTIPLIER)
        // But since your positions are in world coordinates (smaller scale), we need to match that
        final float CHARACTER_SCALE = 8.0f; // CHARACTER_SCALE_MULTIPLIER
        final float CHARACTER_SIZE = 16.0f * CHARACTER_SCALE; // 128 pixels in world scale

        // Weapon dimensions (BIG_SWORD scaled)
        // These should match your actual weapon sprite dimensions after scaling
        // You may need to adjust these based on your actual weapon sprite size
        final float WEAPON_WIDTH_BASE = 7.0f;  // Base weapon width
        final float WEAPON_HEIGHT_BASE = 16.0f; // Base weapon height (sword is taller)
        final float WEAPON_WIDTH = WEAPON_WIDTH_BASE * CHARACTER_SCALE;
        final float WEAPON_HEIGHT = WEAPON_HEIGHT_BASE * CHARACTER_SCALE;

        Rectangle characterHitbox = getPlayerHitbox(player);

        // Calculate weapon position based on facing direction
        float weaponLeft, weaponTop, weaponRight, weaponBottom;

        switch (player.direction) {
            case 1: // UP
                weaponLeft = characterHitbox.left;
                weaponTop = characterHitbox.top - WEAPON_HEIGHT;
                weaponRight = weaponLeft + WEAPON_WIDTH;
                weaponBottom = characterHitbox.top;
                break;

            case 0: // DOWN
                weaponLeft = characterHitbox.left + 2.5f * CHARACTER_SCALE;
                weaponTop = characterHitbox.bottom;
                weaponRight = weaponLeft + WEAPON_WIDTH;
                weaponBottom = weaponTop + WEAPON_HEIGHT;
                break;

            case 2: // LEFT
                weaponLeft = characterHitbox.left - WEAPON_HEIGHT;
                weaponTop = characterHitbox.bottom - WEAPON_WIDTH - 0.75f * CHARACTER_SCALE;
                weaponRight = characterHitbox.left;
                weaponBottom = weaponTop + WEAPON_WIDTH;
                break;

            case 3: // RIGHT
                weaponLeft = characterHitbox.right;
                weaponTop = characterHitbox.bottom - WEAPON_WIDTH - 0.75f * CHARACTER_SCALE;
                weaponRight = weaponLeft + WEAPON_HEIGHT;
                weaponBottom = weaponTop + WEAPON_WIDTH;
                break;

            default:
                // Fallback to UP direction
                weaponLeft = characterHitbox.left;
                weaponTop = characterHitbox.top - WEAPON_HEIGHT;
                weaponRight = weaponLeft + WEAPON_WIDTH;
                weaponBottom = characterHitbox.top;
                break;
        }

        return new Rectangle(weaponLeft, weaponTop, weaponRight, weaponBottom);
    }

    /**
     * Gets the character hitbox for a player based on their position.
     * Character size is 16 * 8 = 128 pixels in world coordinates
     *
     * @param player the player
     * @return the player's character hitbox rectangle
     */
    private Rectangle getPlayerHitbox(Player player) {
        // Character dimensions based on GameConstants
        // CHARACTER_DEFAULT_SIZE = 16
        // CHARACTER_SCALE_MULTIPLIER = 8
        // So character size in world coordinates = 16 * 8 = 128
        final float CHARACTER_SIZE = 16.0f * 8.0f; // 128 pixels

        return new Rectangle(
                player.position.x,
                player.position.y,
                player.position.x + CHARACTER_SIZE,
                player.position.y + CHARACTER_SIZE
        );
    }

    /**
     * Checks if two rectangles intersect using AABB collision detection.
     *
     * @param a the first rectangle
     * @param b the second rectangle
     * @return true if the rectangles intersect, false otherwise
     */
    private boolean rectanglesIntersect(Rectangle a, Rectangle b) {
        return !(a.right < b.left ||
                a.left > b.right ||
                a.bottom < b.top ||
                a.top > b.bottom);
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
        if (distance(player.position, chest.position) > 20f) return;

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

        checkEndConditions();
    }

    /**
     * Checks if the game should end in PvP mode.
     * Ends the game if only one player is alive or if tickCount limit is reached.
     */
    private void checkEndConditions() {
        long aliveCount = players.values().stream().filter(p -> p.alive).count();

        // End the game if one or zero players are alive, or if max ticks reached
        if (aliveCount <= 1 || tickCount >= 3000) {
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
     * Ends the current game session, determines the winner,
     * and broadcasts a {@code "game_ended"} event.
     * In PvP, the winner is the last alive player (or highest XP if tie/time limit).
     */
    public void endGame() {
        phase = GamePhase.ENDED;
        endedAt = System.currentTimeMillis();

        // Determine winner: last alive player or highest XP if all dead/time limit
        List<Player> rankedPlayers = players.values().stream()
                .sorted(Comparator.comparingInt((Player p) -> p.xp).reversed())
                .toList();

        Player winner = null;
        // Prefer last alive player
        for (Player p : rankedPlayers) {
            if (p.alive) {
                winner = p;
                break;
            }
        }
        // If no alive player, fallback to XP
        if (winner == null && !rankedPlayers.isEmpty()) {
            winner = rankedPlayers.get(0);
        }

        // Finalize the game in session service
        sessionService.finalizeGame(game.getGameId(), rankedPlayers, tickCount);

        // Broadcast the end-game event
        broadcastGameEvent(Map.of(
                "type", "game_ended",
                "winnerId", winner == null ? null : winner.getId(),
                "finalScores", rankedPlayers.stream()
                        .map(p -> Map.of(
                                "playerId", p.id,
                                "username", p.username,
                                "xp", p.xp,
                                "alive", p.alive,
                                "position", rankedPlayers.indexOf(p) + 1
                        ))
                        .toList()
        ));

        GameManager.archiveGame(game.getGameId());
    }

    public void removePlayer(Long playerId) {
        Player removed = players.remove(playerId);
        if (removed != null) {
            broadcastGameEvent(Map.of(
                    "type", "player_left",
                    "playerId", playerId
            ));
        }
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