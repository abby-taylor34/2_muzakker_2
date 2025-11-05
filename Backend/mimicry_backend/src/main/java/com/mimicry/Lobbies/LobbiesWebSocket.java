package com.mimicry.Lobbies;

import com.mimicry.Game.Service.GameService;
import com.mimicry.Game.Service.GameSessionManager;
import com.mimicry.Lobbies.LobbiesDTOs.*;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class LobbiesWebSocket {

    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository lobbyParticipantsRepo;
    private final UserRepository userRepo;
    private final GameService gameService;
    private final GameSessionManager sessionManager;
    private final SimpMessagingTemplate messaging;

    @MessageMapping("/lobby/join")
    @Transactional
    public void joinLobby(@Payload LobbyJoinRequest req) {
        try {
            var user = userRepo.findById(req.getUserId())
                    .orElseThrow(() -> new LobbyException("User not found"));
            var lobby = lobbiesRepo.findByLobbyCode(req.getLobbyCode())
                    .orElseThrow(() -> new LobbyException("Lobby not found"));

            if (lobby.getCurrentPlayerCount() >= lobby.getMaxPlayers())
                throw new LobbyFullException();

            if (lobbyParticipantsRepo.existsByLobbyIdAndUserId(lobby.getId(), user.getId()))
                throw new LobbyException("Already in this lobby");

            LobbyParticipants participant = new LobbyParticipants(lobby, user);
            lobbyParticipantsRepo.save(participant);

            // Add to lobby's participant set
            lobby.addParticipant(participant);
            lobbiesRepo.save(lobby);

            broadcastState(lobby.getId());

        } catch (LobbyException e) {
            log.error("Join failed: {}", e.getMessage());
            sendError(req.getUserId(), "JOIN_FAILED", e.getMessage());
        }
    }

    @MessageMapping("/lobby/leave")
    @Transactional
    public void leaveLobby(@Payload ReadyToggleRequest req) {
        try {
            var participant = lobbyParticipantsRepo.findByLobbyIdAndUserId(req.getLobbyId(), req.getUserId())
                    .orElseThrow(() -> new LobbyException("Not in lobby"));
            var lobby = participant.getLobby();

            // Check if leaving user is the owner
            boolean wasOwner = lobby.getOwnerId().equals(req.getUserId());

            lobbyParticipantsRepo.delete(participant);
            lobby.removeParticipant(participant);

            if (lobby.getCurrentPlayerCount() == 0) {
                // Last player left - delete lobby
                lobbiesRepo.delete(lobby);
                broadcastEvent(lobby.getId(), Map.of("type", "LOBBY_DELETED"));
            } else {
                if (wasOwner) {
                    // Transfer ownership to another participant
                    transferOwnership(lobby);
                }
                lobbiesRepo.save(lobby);
                broadcastState(lobby.getId());
            }

        } catch (LobbyException e) {
            log.error("Leave failed: {}", e.getMessage());
            sendError(req.getUserId(), "LEAVE_FAILED", e.getMessage());
        }
    }

    @MessageMapping("/lobby/ready")
    @Transactional
    public void toggleReady(@Payload ReadyToggleRequest req) {
        try {
            var participant = lobbyParticipantsRepo.findByLobbyIdAndUserId(req.getLobbyId(), req.getUserId())
                    .orElseThrow(() -> new LobbyException("Not in lobby"));
            participant.setReady(req.isReady());
            lobbyParticipantsRepo.save(participant);

            broadcastEvent(req.getLobbyId(), Map.of(
                    "type", "READY_CHANGED",
                    "userId", req.getUserId(),
                    "ready", req.isReady()
            ));

            checkAutoStart(req.getLobbyId());

        } catch (LobbyException e) {
            sendError(req.getUserId(), "READY_FAILED", e.getMessage());
        }
    }

    @MessageMapping("/lobby/start")
    @Transactional
    public void startGame(@Payload StartGameRequest req) {
        try {
            var lobby = lobbiesRepo.findById(req.getLobbyId())
                    .orElseThrow(() -> new LobbyException("Lobby not found"));

            if (!lobby.getOwnerId().equals(req.getUserId()))
                throw new LobbyException("Only owner can start");

            if (!lobby.canStartGame())
                throw new LobbyException("Cannot start game - not enough players or invalid state");

            var participants = lobbyParticipantsRepo.findByLobbyId(lobby.getId());
            var game = gameService.startGame(lobby.getId());
            var session = sessionManager.createSession(game.getGameId(), participants, 300);

            // CLEANUP: Clear lobby participants when game starts
            lobbyParticipantsRepo.deleteAll(participants);
            lobby.startGame(game);
            lobbiesRepo.save(lobby);

            broadcastEvent(lobby.getId(), Map.of(
                    "type", "GAME_STARTED",
                    "gameId", game.getGameId()
            ));

        } catch (Exception e) {
            log.error("Start game failed: {}", e.getMessage());
            sendError(req.getUserId(), "START_FAILED", e.getMessage());
        }
    }

    private void transferOwnership(Lobbies lobby) {
        var remainingParticipants = lobbyParticipantsRepo.findByLobbyId(lobby.getId());
        if (!remainingParticipants.isEmpty()) {
            var newOwner = remainingParticipants.get(0).getUser();
            lobby.setOwnerId(newOwner.getId());
            lobbiesRepo.save(lobby);

            broadcastEvent(lobby.getId(), Map.of(
                    "type", "OWNER_CHANGED",
                    "newOwnerId", newOwner.getId(),
                    "newOwnerName", newOwner.getUsername()
            ));
        }
    }

    private void checkAutoStart(Long lobbyId) {
        var participants = lobbyParticipantsRepo.findByLobbyId(lobbyId);
        if (participants.size() >= 2 && participants.stream().allMatch(LobbyParticipants::isReady)) {
            broadcastEvent(lobbyId, Map.of("type", "AUTO_START_READY"));
        }
    }

    private void broadcastState(Long lobbyId) {
        var lobby = lobbiesRepo.findById(lobbyId).orElseThrow();
        var participants = lobbyParticipantsRepo.findByLobbyId(lobbyId);
        var playerList = participants.stream().map(p -> Map.of(
                "userId", p.getUser().getId(),
                "username", p.getUser().getUsername(),
                "ready", p.isReady()
        )).toList();

        Map<String, Object> state = new HashMap<>();
        state.put("lobbyId", lobbyId);
        state.put("name", lobby.getName());
        state.put("players", playerList);
        state.put("ownerId", lobby.getOwnerId());
        state.put("status", lobby.getStatus().name());
        state.put("currentPlayerCount", lobby.getCurrentPlayerCount());
        state.put("maxPlayers", lobby.getMaxPlayers());

        messaging.convertAndSend("/topic/lobby/" + lobbyId + "/state", state);
    }

    private void broadcastEvent(Long lobbyId, Map<String, Object> event) {
        messaging.convertAndSend("/topic/lobby/" + lobbyId + "/events", event);
    }

    private void sendError(Long userId, String code, String message) {
        messaging.convertAndSendToUser(userId.toString(), "/queue/errors",
                Map.of("type", "ERROR", "code", code, "message", message));
    }
}