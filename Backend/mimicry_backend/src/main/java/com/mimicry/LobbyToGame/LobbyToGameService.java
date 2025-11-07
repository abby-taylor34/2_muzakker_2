package com.mimicry.LobbyToGame;

import com.mimicry.Game.*;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Author: Anna Hlusak
 * Date: 10/07/2025, Edits: 11/06/2025
 *
 * LobbyToGameService is responsible for transitioning a lobby into an active game session.
 * It retrieves the lobby and its participants, creates a new {@link Game} entity, registers it
 * in the {@link GameManager}, and broadcasts a "game_starting" event to all connected lobby players.
 *
 * This service acts as the main bridge between the lobby system and the live game WebSocket layer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LobbyToGameService {

    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository participantsRepo;
    private final GameRepository gameRepo;
    private LobbyWebSocketHandler lobbyWebSocketHandler;
    private final Map<Long, Lobbies> activeLobbies;
    private GameSessionService sessionService;
    private final GameParticipantsRepository gameParticipantsRepo;

    /**
     * Starts a new game session for the given lobby.
     *
     * Steps performed:
     *     Validates that the lobby exists and has enough players.
     *     Creates and persists a new {@link Game} entity.
     *     Initializes a new {@link GameSession} in {@link GameManager}.
     *     Broadcasts a "game_starting" event to all connected players via WebSocket.
     *
     * @param lobbyId The unique ID of the lobby to start the game from.
     * @throws RuntimeException if the lobby does not exist or has fewer than 2 players.
     */
    public void startGame(Long lobbyId) {
        Lobbies lobbyEntity = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);
        if (players.size() < 2) throw new RuntimeException("Need at least 2 players to start");

        // Create and persist game
        Game game = new Game(lobbyEntity);
        game = gameRepo.save(game);

        List<GameParticipants> gameParticipants = new ArrayList<>();
        for (LobbyParticipants lp : players) {
            GameParticipants gp = new GameParticipants(game, lp.getUser());
            gameParticipants.add(gameParticipantsRepo.save(gp));
        }

        // Create game session
        GameSession gameSession = GameManager.createGame(game, players, sessionService);
        gameSession.startGame();

        // Update lobby status
        lobbyEntity.startGame();
        lobbiesRepo.save(lobbyEntity);

        lobbyWebSocketHandler.broadcastToLobby(lobbyId, Map.of(
                "type", "game_starting",
                "gameId", game.getGameId(),
                "connectTo", "/ws/game/" + game.getGameId()
        ));

        log.info("Started game {} with {} participants", game.getGameId(), gameParticipants.size());
    }
}
