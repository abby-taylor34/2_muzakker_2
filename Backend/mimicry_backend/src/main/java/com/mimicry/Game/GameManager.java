package com.mimicry.Game;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyToGame.GameWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class GameManager {
    private static final Map<Long, GameSession> activeGames = new ConcurrentHashMap<>();
    private static GameWebSocketHandler wsHandler;
    private final GameRepository gameRepository;

    public GameManager(GameWebSocketHandler wsHandler, GameRepository gameRepository) {
        GameManager.wsHandler = wsHandler;
        this.gameRepository = gameRepository;
    }

    public static GameSession createGame(Game game, List<LobbyParticipants> players) {
        GameSession gameSession = new GameSession(game, players);
        activeGames.put(game.getGameId(), gameSession);
        log.info("Created game session for game ID: {}", game.getGameId());
        return gameSession;
    }

    public static GameSession getGame(Long gameId) {
        return activeGames.get(gameId);
    }

    public static void removeGame(Long gameId) {
        activeGames.remove(gameId);
        log.info("Removed game session for game ID: {}", gameId);
    }

    public static void broadcastToGame(Long gameId, Map<String, Object> message) {
        if (wsHandler != null) {
            wsHandler.broadcastToGame(gameId, message);
        }
    }

    @Scheduled(fixedRate = 100) // 10 ticks per second
    public void gameTick() {
        activeGames.values().forEach(game -> {
            if (game.getPhase() == GameSession.GamePhase.ACTIVE) {
                game.tick();
            }
        });
    }
}