package com.mimicry.LobbyToGame;

import com.mimicry.Game.Game;
import com.mimicry.Game.GameManager;
import com.mimicry.Game.GameRepository;
import com.mimicry.Game.GameSession;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LobbyToGameService {
    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository participantsRepo;
    private final GameRepository gameRepo;
    private final WebSocketService webSocketService; // For broadcasting
    private final Map<Long, Lobbies> activeLobbies;

    public void startGame(Long lobbyId) {
        Lobbies lobbyEntity = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);

        if (players.size() < 2) {
            throw new RuntimeException("Need at least 2 players to start");
        }

        Game game = new Game(lobbyEntity);
        game = gameRepo.save(game); // Save to get the generated gameId

        // FIX 2: Pass Game object instead of Long
        GameSession gameSession = GameManager.createGame(game, players);

        // FIX 3: Use WebSocket service instead of Lobbies.broadcastToAll()
        webSocketService.broadcastToLobby(lobbyId, Map.of(
                "type", "game_starting",
                "gameId", game.getGameId(), // Use actual game ID, not lobbyId
                "connectTo", "/ws/game/" + game.getGameId()
        ));

        log.info("Game started from lobby {} with game ID {}", lobbyId, game.getGameId());
    }
}