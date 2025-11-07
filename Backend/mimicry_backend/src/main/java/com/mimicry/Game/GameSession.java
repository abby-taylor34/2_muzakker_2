package com.mimicry.Game;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Data
public class GameSession {
    private Game game; // Reference to persistent game entity
    private Map<Long, Player> players = new ConcurrentHashMap<>();
    private Map<String, Chest> chests = new ConcurrentHashMap<>();
    private Map<String, Monster> monsters = new ConcurrentHashMap<>();
    private GamePhase phase = GamePhase.WAITING;
    private int tickCount = 0;

    // Inner classes for game objects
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

        public boolean canAttack() {
            return System.currentTimeMillis() - lastAttackTime > 1000;
        }

        public Map<String, Object> toMap() {
            return Map.of(
                    "id", id, "username", username,
                    "position", Map.of("x", position.x, "y", position.y),
                    "hp", hp, "xp", xp, "alive", alive
            );
        }
    }

    @Data
    public static class Chest {
        private String id;
        private Position position;
        private boolean opened = false;
        private boolean mainChest = false;
    }

    @Data
    public static class Monster {
        private String id;
        private Position position;
        private int health = 100;
        private int xpReward = 25;
    }

    public record Position(float x, float y) {}

    public enum GamePhase { WAITING, ACTIVE, ENDED }

    public GameSession(Game game, List<LobbyParticipants> lobbyPlayers) {
        this.game = game;
        initializePlayers(lobbyPlayers);
        generateChests();
        generateMonsters();
    }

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

    private void generateChests() {
        // Main chest
        Chest main = new Chest();
        main.id = "main_" + game.getGameId();
        main.position = new Position(10, 10);
        main.mainChest = true;
        chests.put(main.id, main);

        // Small chests
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            Chest chest = new Chest();
            chest.id = "chest_" + game.getGameId() + "_" + i;
            chest.position = new Position(rand.nextFloat() * 18 + 1, rand.nextFloat() * 18 + 1);
            chests.put(chest.id, chest);
        }
    }

    private void generateMonsters() {
        Random rand = new Random();
        for (int i = 0; i < 8; i++) {
            Monster monster = new Monster();
            monster.id = "monster_" + game.getGameId() + "_" + i;
            monster.position = new Position(rand.nextFloat() * 15 + 2.5f, rand.nextFloat() * 15 + 2.5f);
            monsters.put(monster.id, monster);
        }
    }

    // Game logic methods (same as before)
    public void updatePlayerPosition(Long playerId, Position pos, int direction) {
        Player player = players.get(playerId);
        if (player != null && player.alive) {
            player.position = pos;
            player.direction = direction;
        }
    }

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

    public void handleChestOpen(Long playerId, String chestId) {
        Player player = players.get(playerId);
        Chest chest = chests.get(chestId);

        if (player == null || !player.alive || chest == null || chest.opened) return;
        if (distance(player.position, chest.position) > 2f) return;

        chest.opened = true;
        int xp = chest.mainChest ? 100 : 25;
        player.xp += xp;

        broadcastGameEvent(Map.of(
                "type", "chest_opened", "playerId", playerId,
                "chestId", chestId, "xp", xp, "mainChest", chest.mainChest
        ));
    }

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

    public void startGame() {
        phase = GamePhase.ACTIVE;
        game.startGame(); // Update persistent entity
        broadcastGameEvent(Map.of("type", "game_started"));
    }

    public void endGame() {
        phase = GamePhase.ENDED;

        // Determine winner based on XP
        Player winner = players.values().stream()
                .max(Comparator.comparingInt(p -> p.xp))
                .orElse(null);

        if (winner != null) {
            // This would need to be implemented to convert to User entity
            // game.endGame(winnerUser);
        }

        broadcastGameEvent(Map.of(
                "type", "game_ended",
                "finalScores", players.values().stream()
                        .map(p -> Map.of("playerId", p.id, "xp", p.xp))
                        .toList()
        ));
    }

    private float distance(Position a, Position b) {
        float dx = a.x - b.x;
        float dy = a.y - b.y;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private void broadcastGameEvent(Map<String, Object> event) {
        GameManager.broadcastToGame(game.getGameId(), event);
    }
}