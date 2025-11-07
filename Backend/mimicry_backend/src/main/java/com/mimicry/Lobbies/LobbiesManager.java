package com.mimicry.Lobbies;

import com.mimicry.Game.Game;
import com.mimicry.Game.GameManager;
import com.mimicry.Game.GameRepository;
import com.mimicry.Game.GameSession;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.LobbyToGame.LobbyToGameService;
import com.mimicry.User.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class LobbiesManager {

    private final LobbiesRepository lobbiesRepo;
    private final GameRepository gameRepo;
    private final LobbyToGameService lobbyToGameService;
    private final LobbyParticipantsRepository participantsRepo;
    private final Map<Long, LobbiesSession> activeLobbies = new ConcurrentHashMap<>();

    /**
     * Join an existing lobby by code.
     */
    public Lobbies joinLobby(int lobbyCode, Long userId) {
        Lobbies lobbyEntity = lobbiesRepo.findByLobbyCode(lobbyCode)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        // Check if full
        long playerCount = participantsRepo.countByLobbyId(lobbyEntity.getId());
        if (playerCount >= 4) {
            throw new RuntimeException("Lobby full");
        }

        // Add player (mock user object)
        LobbyParticipants participant = new LobbyParticipants(lobbyEntity,
                new User(userId, "username"));
        participantsRepo.save(participant);

        // Create or get in-memory session
        LobbiesSession lobbySession = activeLobbies.computeIfAbsent(
                lobbyEntity.getId(),
                id -> new LobbiesSession(lobbyEntity)
        );

        log.info("Player {} joined lobby {}", userId, lobbyCode);
        return lobbyEntity;
    }

    /**
     * Leave the lobby, removing user and deleting lobby if empty.
     */
    public void leaveLobby(Long lobbyId, Long userId) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(participantsRepo::delete);

        // Remove lobby if empty
        long remaining = participantsRepo.countByLobbyId(lobbyId);
        if (remaining == 0) {
            activeLobbies.remove(lobbyId);
            lobbiesRepo.deleteById(lobbyId);
        }

        log.info("Player {} left lobby {}", userId, lobbyId);
    }

    /**
     * Set player's ready state.
     */
    public void setPlayerReady(Long lobbyId, Long userId, boolean ready) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(p -> {
                    p.setReady(ready);
                    participantsRepo.save(p);
                });
    }

    /**
     * Set player's chosen character.
     */
    public void setPlayerCharacter(Long lobbyId, Long userId, String character) {
        participantsRepo.findByLobbyIdAndUserId(lobbyId, userId)
                .ifPresent(p -> {
                    p.setCharacterDecal(character);
                    participantsRepo.save(p);
                });
    }

    /**
     * Starts a game for this lobby.
     */
    public void startGame(Long lobbyId) {
        Lobbies lobbyEntity = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);

        if (players.size() < 2) {
            throw new RuntimeException("Need at least 2 players to start");
        }

        Game game = new Game(lobbyEntity);
        game = gameRepo.save(game);

        // Create game session
        GameSession gameSession = GameManager.createGame(game, players);

        // Notify all lobby players to connect to game WebSocket
        LobbiesSession lobbySession = activeLobbies.get(lobbyId);
        if (lobbySession != null) {
            lobbySession.broadcastToAll(Map.of(
                    "type", "game_starting",
                    "gameId", lobbyId,
                    "connectTo", "/ws/game"
            ));
        }

        log.info("Game started from lobby {}", lobbyId);
    }

    /**
     * Get all players in a lobby.
     */
    public List<Map<String, Object>> getLobbyPlayers(Long lobbyId) {
        return participantsRepo.findByLobbyId(lobbyId).stream()
                .map(p -> Map.<String, Object>of(
                        "userId", p.getUser().getId(),
                        "username", p.getUser().getUsername(),
                        "ready", p.isReady(),
                        "character", p.getCharacterDecal()
                ))
                .toList();
    }

    /**
     * Check if all players in the lobby are ready.
     */
    public boolean areAllPlayersReady(Long lobbyId) {
        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);
        return !players.isEmpty() && players.stream().allMatch(LobbyParticipants::isReady);
    }

    /**
     * Check if a game can start based on player count.
     */
    public boolean canStartGame(Long lobbyId) {
        List<LobbyParticipants> players = participantsRepo.findByLobbyId(lobbyId);
        return players.size() >= 2 && players.size() <= 4;
    }

    /**
     * Get the in-memory LobbySession for a lobby.
     */
    public LobbiesSession getLobby(Long lobbyId) {
        return activeLobbies.get(lobbyId);
    }
}
