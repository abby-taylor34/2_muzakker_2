package com.mimicry.Game;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
//import com.mimicry.Maps.Maps;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {
    private final GameRepository gameRepo;
    private final LobbyParticipantsRepository lobbyParticipantsRepo;
    private final LobbiesRepository lobbiesRepo;
    private final GameManager gameManager;

    @PostMapping("/start/{lobbyId}")
    public ResponseEntity<Map<String, Object>> startGame(@PathVariable Long lobbyId) {
        // Get lobby and create persistent game record
        Lobbies lobby = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

//        Maps defaultMap = new Maps();

        Game game = new Game(lobby);
        game = gameRepo.save(game);

        // Get players from lobby
        List<LobbyParticipants> players = lobbyParticipantsRepo.findByLobbyId(lobbyId);

        // Create game session
        GameSession gameSession = gameManager.createGame(game, players);
        gameSession.startGame();

        // Update lobby status
        lobby.startGame();
        lobbiesRepo.save(lobby);

        return ResponseEntity.ok(Map.of(
                "gameId", game.getGameId(),
                "players", players.size()
        ));
    }

    @GetMapping("/{gameId}/state")
    public ResponseEntity<Map<String, Object>> getGameState(@PathVariable Long gameId) {
        GameSession game = GameManager.getGame(gameId);
        if (game == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(Map.of(
                "gameId", gameId,
                "phase", game.getPhase(),
                "players", game.getPlayers().size(),
                "tick", game.getTickCount()
        ));
    }
}