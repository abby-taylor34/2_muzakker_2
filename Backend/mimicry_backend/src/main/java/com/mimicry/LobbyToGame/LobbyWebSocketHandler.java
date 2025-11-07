package com.mimicry.LobbyToGame;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class LobbyWebSocketHandler implements WebSocketHandler {

    private final ObjectMapper mapper = new ObjectMapper();
    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository participantsRepo;
    private final UserRepository userRepo;
    private final LobbyToGameService lobbyToGameService;

    private final Map<Long, Set<WebSocketSession>> lobbySessions = new ConcurrentHashMap<>();
    private final Map<String, LobbySessionInfo> sessionInfo = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Lobby WS connected: {}", session.getId());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        try {
            Map<String, Object> payload = mapper.readValue((String) message.getPayload(), Map.class);
            String action = (String) payload.get("action");
            Long userId = Long.valueOf(payload.get("userId").toString());

            switch (action) {
                case "join" -> handleJoin(session, userId, payload);
                case "leave" -> handleLeave(session, userId);
                case "ready" -> handleReady(session, userId, payload);
                case "start" -> handleStart(session, userId);
                case "character" -> handleCharacter(session, userId, payload);
                default -> sendError(session, "Unknown action: " + action, userId);
            }

        } catch (Exception e) {
            log.error("Lobby WS error", e);
            sendError(session, "Invalid message", null);
        }
    }

    private void handleJoin(WebSocketSession session, Long userId, Map<String, Object> payload) {
        try {
            int lobbyCode = ((Number) payload.get("lobbyCode")).intValue();

            Lobbies lobby = lobbiesRepo.findByLobbyCode(lobbyCode)
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            User user = userRepo.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if user can join
            if (!lobby.canAddPlayer()) {
                throw new RuntimeException("Lobby is full or not accepting players");
            }

            if (participantsRepo.existsByLobbyIdAndUserId(lobby.getId(), userId)) {
                throw new RuntimeException("Already in this lobby");
            }

            // Add participant
            LobbyParticipants participant = new LobbyParticipants(lobby, user);
            participantsRepo.save(participant);
            lobby.addPlayer();
            lobbiesRepo.save(lobby);

            // Track session
            sessionInfo.put(session.getId(), new LobbySessionInfo(lobby.getId(), userId));
            lobbySessions.computeIfAbsent(lobby.getId(), k -> ConcurrentHashMap.newKeySet()).add(session);

            // Notify success and broadcast updated state
            sendToSession(session, Map.of("type", "join_success", "lobbyId", lobby.getId()));
            broadcastLobbyState(lobby.getId());

        } catch (Exception e) {
            sendError(session, e.getMessage(), userId);
        }
    }

    private void handleLeave(WebSocketSession session, Long userId) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            Lobbies lobby = lobbiesRepo.findById(info.lobbyId())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            // Remove participant
            participantsRepo.deleteByLobbyIdAndUserId(info.lobbyId(), userId);
            lobby.removePlayer();

            // Handle empty lobby or ownership transfer
            long remainingPlayers = participantsRepo.countByLobbyId(info.lobbyId());
            if (remainingPlayers == 0) {
                lobbiesRepo.delete(lobby);
                broadcastToLobby(info.lobbyId(), Map.of("type", "lobby_deleted"));
            } else {
                // Transfer ownership if owner left
                if (lobby.getOwnerId().equals(userId)) {
                    transferOwnership(lobby);
                }
                lobbiesRepo.save(lobby);
                broadcastLobbyState(info.lobbyId());
            }

            // Cleanup session
            cleanupSession(session, info.lobbyId());
            sendToSession(session, Map.of("type", "leave_success"));

        } catch (Exception e) {
            sendError(session, e.getMessage(), userId);
        }
    }

    private void handleReady(WebSocketSession session, Long userId, Map<String, Object> payload) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            boolean ready = (Boolean) payload.get("ready");
            LobbyParticipants participant = participantsRepo.findByLobbyIdAndUserId(info.lobbyId(), userId)
                    .orElseThrow(() -> new RuntimeException("Not in lobby"));

            participant.setReady(ready);
            participantsRepo.save(participant);

            broadcastToLobby(info.lobbyId(), Map.of(
                    "type", "player_ready",
                    "userId", userId,
                    "ready", ready
            ));

            // Check if all players ready
            checkAllReady(info.lobbyId());

        } catch (Exception e) {
            sendError(session, e.getMessage(), userId);
        }
    }

    private void handleStart(WebSocketSession session, Long userId) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            Lobbies lobby = lobbiesRepo.findById(info.lobbyId())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            if (!lobby.getOwnerId().equals(userId)) {
                throw new RuntimeException("Only lobby owner can start game");
            }

            lobbyToGameService.startGame(info.lobbyId());
            sendToSession(session, Map.of("type", "start_success"));

        } catch (Exception e) {
            sendError(session, e.getMessage(), userId);
        }
    }

    private void handleCharacter(WebSocketSession session, Long userId, Map<String, Object> payload) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) return;

        try {
            String character = (String) payload.get("character");
            LobbyParticipants participant = participantsRepo.findByLobbyIdAndUserId(info.lobbyId(), userId)
                    .orElseThrow(() -> new RuntimeException("Not in lobby"));

            participant.setCharacterDecal(character);
            participantsRepo.save(participant);

            broadcastToLobby(info.lobbyId(), Map.of(
                    "type", "character_changed",
                    "userId", userId,
                    "character", character
            ));

        } catch (Exception e) {
            sendError(session, e.getMessage(), userId);
        }
    }

    private void broadcastLobbyState(Long lobbyId) {
        try {
            Lobbies lobby = lobbiesRepo.findById(lobbyId).orElseThrow();
            List<LobbyParticipants> participants = participantsRepo.findByLobbyId(lobbyId);

            List<Map<String, Object>> players = participants.stream()
                    .map(p -> Map.<String, Object>of(
                            "userId", p.getUser().getId(),
                            "username", p.getUser().getUsername(),
                            "ready", p.isReady(),
                            "character", p.getCharacterDecal(),
                            "isOwner", lobby.getOwnerId().equals(p.getUser().getId())
                    ))
                    .toList();

            Map<String, Object> state = Map.of(
                    "type", "lobby_state",
                    "lobbyId", lobby.getId(),
                    "lobbyCode", lobby.getLobbyCode(),
                    "players", players,
                    "ownerId", lobby.getOwnerId(),
                    "status", lobby.getStatus().name(),
                    "playerCount", players.size(),
                    "maxPlayers", lobby.getMaxPlayers(),
                    "canStart", lobby.canStartGame()
            );

            broadcastToLobby(lobbyId, state);

        } catch (Exception e) {
            log.error("Failed to broadcast lobby state", e);
        }
    }

    private void checkAllReady(Long lobbyId) {
        long readyCount = participantsRepo.countReadyPlayers(lobbyId);
        long totalPlayers = participantsRepo.countByLobbyId(lobbyId);

        if (readyCount == totalPlayers && totalPlayers >= 2) {
            broadcastToLobby(lobbyId, Map.of("type", "all_players_ready"));
        }
    }

    private void transferOwnership(Lobbies lobby) {
        List<LobbyParticipants> participants = participantsRepo.findByLobbyId(lobby.getId());
        if (!participants.isEmpty()) {
            User newOwner = participants.get(0).getUser();
            lobby.setOwnerId(newOwner.getId());
            lobbiesRepo.save(lobby);

            broadcastToLobby(lobby.getId(), Map.of(
                    "type", "owner_changed",
                    "newOwnerId", newOwner.getId(),
                    "newOwnerName", newOwner.getUsername()
            ));
        }
    }

    private void broadcastToLobby(Long lobbyId, Map<String, Object> message) {
        Set<WebSocketSession> sessions = lobbySessions.get(lobbyId);
        if (sessions == null) return;

        sessions.forEach(session -> sendToSession(session, message));
    }

    private void sendToSession(WebSocketSession session, Object data) {
        try {
            session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
        } catch (IOException e) {
            log.error("Send error", e);
        }
    }

    private void sendError(WebSocketSession session, String error, Long userId) {
        sendToSession(session, Map.of("type", "error", "message", error, "userId", userId));
    }

    private void cleanupSession(WebSocketSession session, Long lobbyId) {
        sessionInfo.remove(session.getId());
        Set<WebSocketSession> sessions = lobbySessions.get(lobbyId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                lobbySessions.remove(lobbyId);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info != null) {
            handleLeave(session, info.userId());
        }
        log.info("Lobby WS disconnected: {}", session.getId());
    }

    @Override public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Lobby WS transport error", exception);
    }

    @Override public boolean supportsPartialMessages() { return false; }

    private record LobbySessionInfo(Long lobbyId, Long userId) {}
}