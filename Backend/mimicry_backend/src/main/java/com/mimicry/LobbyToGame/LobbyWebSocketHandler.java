package com.mimicry.LobbyToGame;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimicry.Game.GameManager;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages real-time, lobby-level WebSocket communication between clients and server.
 *
 * Responsibilities
 *   Accepts JSON messages from clients connected to the lobby WebSocket endpoint.
 *   Validates messages and updates persistent lobby state (via repositories).
 *   Tracks active WebSocket sessions grouped by lobby id (in-memory).
 *   Broadcasts lobby-level events to all participants in a lobby.
 *   Invokes {@link LobbyToGameService} to transition a lobby into a {@link com.mimicry.Game.GameSession}.
 *
 * Message format conventions
 * Incoming messages are expected to be JSON objects and must contain an {@code action} field:
 *
 * {
 *   "action": "join" | "leave" | "ready" | "start" | "character",
 *   "userId": 123,
 *   // additional fields depending on action...
 * }
 *
 * Responses and broadcasts are JSON objects with a top-level {@code type} field that describes
 * the message purpose (e.g., {@code "lobby_state"}, {@code "player_ready"}, {@code "error"}).
 *
 * Security
 * This handler assumes that the userId included in messages is trusted or verified elsewhere
 * (e.g., via a WebSocket handshake that associates a principal). If not, you must validate the
 * user identity (JWT, session cookie, etc.) on connection before processing messages.
 *
 * Reconnection behavior
 * Clients that disconnect should reconnect and re-join the lobby (send {@code action:"join"})
 * to recover state. Server-side session state is ephemeral and will be cleaned if no sessions
 * remain for the lobby.
 *
 * Broadcast events (emitted by this handler)
 *   {@code join_success} — emitted to the joining client when join completes.
 *   {@code leave_success} — emitted to the leaving client on successful leave.
 *   {@code lobby_state} — emitted to all lobby participants whenever lobby metadata changes.
 *   {@code player_ready} — emitted to the lobby when a player's ready state toggles.
 *   {@code all_players_ready} — emitted when all players are ready and minimum players satisfied.
 *   {@code owner_changed} — emitted when lobby ownership transfers.
 *   {@code lobby_deleted} — emitted when the lobby is deleted due to vacancy.
 *   {@code start_success} — returned to owner when {@code start} action triggers the transition to game.
 *   {@code error} — returned to a client for validation, permission, or runtime errors.
 *
 * Author: Anna Hlusak
 * Date: 10/07/2025,
 */

@Slf4j
@Component
public class LobbyWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper mapper = new ObjectMapper();
    private final LobbiesRepository lobbiesRepo;
    private final LobbyParticipantsRepository participantsRepo;
    private final UserRepository userRepo;

    private LobbyToGameService lobbyToGameService;

    public LobbyWebSocketHandler(
            LobbiesRepository lobbiesRepo,
            LobbyParticipantsRepository participantsRepo,
            UserRepository userRepo
    ) {
        this.lobbiesRepo = lobbiesRepo;
        this.participantsRepo = participantsRepo;
        this.userRepo = userRepo;
    }

    @Autowired
    public void setLobbyToGameService(LobbyToGameService lobbyToGameService) {
        this.lobbyToGameService = lobbyToGameService;
    }

    /**
     * Map from lobbyId -> set of WebSocket sessions connected to that lobby.
     * Use ConcurrentHashMap + thread-safe set for concurrent access.
     */
    private final Map<Long, Set<WebSocketSession>> lobbySessions = new ConcurrentHashMap<>();

    /**
     * Map from sessionId -> LobbySessionInfo (which contains lobbyId and userId).
     * Allows quick lookup of which lobby / user a given session belongs to.
     */
    private final Map<String, LobbySessionInfo> sessionInfo = new ConcurrentHashMap<>();

    // ----------------------
    // WebSocket lifecycle
    // ----------------------

    /**
     * Called when a new WebSocket connection is established.
     *
     * Note: clients should not assume they are associated with a lobby until they
     * send a {@code join} action and receive a {@code join_success} response.
     *
     * @param session the WebSocket session that was opened
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Lobby WS connected: {}", session.getId());
    }

    /**
     * Handles an incoming text message from a client.
     *
     * Validates JSON payload, routes to appropriate handler for the declared {@code action},
     * and catches exceptions to return a structured error response.
     *
     * @param session the session that sent the message
     * @param message the incoming WebSocket message (expected TextMessage)
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {
        try {
            // parse payload
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue((String) message.getPayload(), Map.class);

            // required: action and userId
            String action = (String) payload.get("action");
            if (action == null) {
                sendError(session, "Missing 'action' field", null);
                return;
            }
            Object userObj = payload.get("userId");
            if (userObj == null) {
                sendError(session, "Missing 'userId' field", null);
                return;
            }
            Long userId = Long.valueOf(userObj.toString());

            // route by action
            switch (action) {
                case "join" -> handleJoin(session, userId, payload);
                case "leave" -> handleLeave(session, userId);
                case "ready" -> handleReady(session, userId, payload);
                case "start" -> handleStart(session, userId);
                case "character" -> handleCharacter(session, userId, payload);
                default -> sendError(session, "Unknown action: " + action, userId);
            }
        } catch (Exception e) {
            log.error("Lobby WS error parsing/handling message", e);
            sendError(session, "Invalid message format or internal error", null);
        }
    }

    // ----------------------
    // Action handlers
    // ----------------------

    /**
     * Handle a client's request to join a lobby by lobbyCode.
     *
     * <Expected request payload:
     *
     * {
     *   "action": "join",
     *   "userId": 123,
     *   "lobbyCode": 555123
     * }
     *
     * On success:
     * - Persists a {@link LobbyParticipants} entry.
     * - Increments lobby player count (via {@link Lobbies#addPlayer(LobbyParticipants)}).
     * - Stores mapping from session -> (lobbyId, userId).
     * - Adds session to {@code lobbySessions.get(lobbyId)} set.
     * - Sends {@code {"type":"join_success","lobbyId":...}} to joining client.
     * - Broadcasts updated {@code lobby_state} to all lobby participants.</p>
     *
     * Errors:
     * - "Lobby not found", "User not found", "Lobby is full or locked", "Already in this lobby"</p>
     *
     * @param session incoming WebSocket session
     * @param userId  id of the user attempting to join
     * @param payload full parsed JSON payload (must include {@code lobbyCode})
     */
    private void handleJoin(WebSocketSession session, Long userId, Map<String, Object> payload) {
        try {
            if (!payload.containsKey("lobbyCode")) {
                sendError(session, "Missing 'lobbyCode' in join request", userId);
                return;
            }

            int lobbyCode = ((Number) payload.get("lobbyCode")).intValue();

            Lobbies lobby = lobbiesRepo.findByLobbyCode(lobbyCode)
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));
            User user = userRepo.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if participant already exists
            Optional<LobbyParticipants> existingOpt =
                    participantsRepo.findByLobbyIdAndUserId(lobby.getId(), userId);

            LobbyParticipants participant;
            if (existingOpt.isEmpty()) {
                // Only add if they don't exist yet
                if (!lobby.canAddPlayer()) {
                    throw new RuntimeException("Lobby is full or not accepting players");
                }

                participant = new LobbyParticipants(lobby, user);
                participantsRepo.save(participant); // Save the participant first
                lobby.addPlayer(participant);
                lobbiesRepo.save(lobby);

                log.info("Added new participant: user {} to lobby {}", userId, lobby.getId());
            } else {
                participant = existingOpt.get();
                log.info("User {} already participant in lobby {}, registering WebSocket only",
                        userId, lobby.getId());
            }

            // Track session -> (lobbyId, userId)
            sessionInfo.put(session.getId(), new LobbySessionInfo(lobby.getId(), userId));
            lobbySessions.computeIfAbsent(lobby.getId(), k -> ConcurrentHashMap.newKeySet()).add(session);

            // Notify joining client
            sendToSession(session, Map.of(
                    "type", "join_success",
                    "lobbyId", lobby.getId(),
                    "participantId", participant.getId() // Send the actual participant ID
            ));

            // Broadcast to ALL players that someone joined
            broadcastToLobby(lobby.getId(), Map.of(
                    "type", "player_joined",
                    "userId", userId,
                    "username", user.getUsername(),
                    "participantId", participant.getId()
            ));

            // Broadcast updated lobby state to everyone
            broadcastLobbyState(lobby.getId());

        } catch (Exception e) {
            log.warn("handleJoin failed: {}", e.getMessage());
            sendError(session, e.getMessage(), userId);
        }
    }
    }

    /**
     * Handle a client's request to leave its current lobby.
     *
     * Expected request payload:
     *
     * {
     *   "action": "leave",
     *   "userId": 123
     * }
     *
     * Behavior:
     * - Validates that the session belongs to a lobby.
     * - Removes the {@link LobbyParticipants} entry for the (lobbyId,userId).
     * - Decrements player count (via {@link Lobbies#removePlayer()}) and persists the lobby.
     * - If lobby becomes empty, deletes the lobby and broadcasts {@code lobby_deleted} to clients.
     * - If owner leaves and players remain, transfers ownership and broadcasts {@code owner_changed} and {@code lobby_state}.</p>
     *
     * @param session the session requesting to leave
     * @param userId  id of user requesting leave
     */
    private void handleLeave(WebSocketSession session, Long userId) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            Lobbies lobby = lobbiesRepo.findById(info.lobbyId())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            // Remove participant and update lobby counters
            participantsRepo.deleteByLobbyIdAndUserId(info.lobbyId(), userId);
            lobby.removePlayer();

            long remainingPlayers = participantsRepo.countByLobbyId(info.lobbyId());
            if (remainingPlayers == 0) {
                // Only delete if game hasn't started or is completed
                if (lobby.getStatus() == Lobbies.LobbyStatus.WAITING ||
                        lobby.getStatus() == Lobbies.LobbyStatus.COMPLETED) {
                    lobbiesRepo.delete(lobby);
                    broadcastToLobby(info.lobbyId(), Map.of("type", "lobby_deleted"));
                } else {
                    log.warn("Lobby {} empty but game still active, not deleting", lobby.getId());
                }
            } else {
                // If owner left, transfer ownership to first joined participant
                if (lobby.getOwnerId().equals(userId)) {
                    transferOwnership(lobby);
                }
                lobbiesRepo.save(lobby);
                broadcastLobbyState(info.lobbyId());
            }

            // remove session mapping and notify leaving client
            cleanupSession(session, info.lobbyId());
            sendToSession(session, Map.of("type", "leave_success"));

        } catch (Exception e) {
            log.warn("handleLeave failed: {}", e.getMessage());
            sendError(session, e.getMessage(), userId);
        }
    }

    /**
     * Toggle or set a player's ready state.
     *
     * <p><b>Expected request payload</b>:
     * <pre>
     * {
     *   "action": "ready",
     *   "userId": 123,
     *   "ready": true
     * }
     * </pre>
     *
     * <p>Behavior:
     * - Validates the session is associated with a lobby and participant exists.
     * - Updates the participant ready flag and persists it.
     * - Broadcasts {@code player_ready} to the lobby.
     * - Calls {@link #checkAllReady(Long)} to potentially broadcast {@code all_players_ready}.</p>
     *
     * @param session the client's session
     * @param userId  the user's id
     * @param payload full payload which must contain a boolean {@code ready}
     */
    private void handleReady(WebSocketSession session, Long userId, Map<String, Object> payload) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            if (!payload.containsKey("ready")) {
                sendError(session, "Missing 'ready' boolean", userId);
                return;
            }
            boolean ready = Boolean.parseBoolean(payload.get("ready").toString());

            // Fetch the participant using userId
            LobbyParticipants participant = participantsRepo.findByLobbyIdAndUserId(info.lobbyId(), userId)
                    .orElseThrow(() -> new RuntimeException("Not in lobby"));

            // Update ready status and persist
            participant.setReady(ready);
            participantsRepo.save(participant);

            // Notify the lobby with userId (not participantId)
            broadcastToLobby(info.lobbyId(), Map.of(
                    "type", "player_ready",
                    "userId", userId,  // Use userId here
                    "ready", ready
            ));

            checkAllReady(info.lobbyId());

        } catch (Exception e) {
            log.warn("handleReady failed: {}", e.getMessage());
            sendError(session, e.getMessage(), userId);
        }
    }

    /**
     * Handle a lobby owner requesting to start the game.
     *
     * Expected request payload:
     *
     * {
     *   "action": "start",
     *   "userId": 123
     * }
     *
     * Behavior:
     * - Validates session->lobby mapping and owner permission.
     * - Invokes {@link LobbyToGameService#startGame(Long)} which creates a {@link com.mimicry.Game.Game}
     *   and registers a {@link com.mimicry.Game.GameSession} via {@link GameManager}.</p>
     *
     * @param session the owner's session
     * @param userId  user's id (must be lobby owner)
     */
    private void handleStart(WebSocketSession session, Long userId) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) {
            sendError(session, "Not in a lobby", userId);
            return;
        }

        try {
            Lobbies lobby = lobbiesRepo.findById(info.lobbyId())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));
            if (!lobby.getOwnerId().equals(userId))
                throw new RuntimeException("Only the lobby owner can start the game");

            lobbyToGameService.startGame(info.lobbyId());
            sendToSession(session, Map.of("type", "start_success"));

        } catch (Exception e) {
            log.warn("handleStart failed: {}", e.getMessage());
            sendError(session, e.getMessage(), userId);
        }
    }

    /**
     * Handle updates to character selection for a participant.
     *
     * <p><b>Expected payload</b>:
     * <pre>
     * {
     *   "action": "character",
     *   "userId": 123,
     *   "character": "knight_decals_v2"
     * }
     * </pre>
     *
     * @param session the client's session
     * @param userId  the user's id
     * @param payload payload containing {@code character}
     */
    private void handleCharacter(WebSocketSession session, Long userId, Map<String, Object> payload) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info == null) return;

        try {
            if (!payload.containsKey("character")) {
                sendError(session, "Missing 'character' field", userId);
                return;
            }
            String character = (String) payload.get("character");

            // Fetch participant using Optional
            LobbyParticipants participant = participantsRepo.findByLobbyIdAndUserId(info.lobbyId(), userId)
                    .orElseThrow(() -> new RuntimeException("Not in lobby"));

            // Update character selection and persist
            participant.setCharacterDecal(character);
            participantsRepo.save(participant);

            // Broadcast change to lobby
            broadcastToLobby(info.lobbyId(), Map.of(
                    "type", "character_changed",
                    "userId", userId,
                    "character", character
            ));

        } catch (Exception e) {
            log.warn("handleCharacter failed: {}", e.getMessage());
            sendError(session, e.getMessage(), userId);
        }
    }

    // ----------------------
    // Helper & broadcast methods
    // ----------------------

    /**
     * Builds and broadcasts a snapshot of the lobby state to all sessions in the lobby.
     *
     * <p>Broadcasted {@code lobby_state} schema:
     * <pre>
     * {
     *   "type": "lobby_state",
     *   "lobbyId": 123,
     *   "lobbyCode": 555123,
     *   "players": [
     *     { "userId": 1, "username": "alice", "ready": true, "character": "x", "isOwner": false },
     *     ...
     *   ],
     *   "ownerId": 1,
     *   "status": "WAITING",
     *   "playerCount": 3,
     *   "maxPlayers": 4,
     *   "canStart": true
     * }
     * </pre>
     * </p>
     *
     * @param lobbyId id of the lobby to broadcast
     */
    @Transactional(readOnly = true)
    public void broadcastLobbyState(Long lobbyId) {
        try {
            Lobbies lobby = lobbiesRepo.findById(lobbyId).orElseThrow();
            List<LobbyParticipants> participants = participantsRepo.findByLobbyId(lobbyId);

            List<Map<String, Object>> players = participants.stream()
                    .map(p -> Map.<String, Object>of(
                            "userId", p.getUser().getId(),
                            "username", p.getUser().getUsername(),
                            "ready", p.isReady(),
                            "character", p.getCharacterDecal(),
                            "isOwner", lobby.getOwnerId() != null && lobby.getOwnerId().equals(p.getUser().getId())
                    )).toList();

            Map<String, Object> state = Map.of(
                    "type", "lobby_state",
                    "lobbyId", lobby.getId(),
                    "lobbyCode", lobby.getLobbyCode(),
                    "players", players,
                    "ownerId", lobby.getOwnerId(),
                    "status", lobby.getStatus().name(),
                    "playerCount", players.size(),
                    "maxPlayers", 4,
                    "canStart", lobby.canStartGame()
            );

            broadcastToLobby(lobbyId, state);

        } catch (Exception e) {
            log.error("Failed to broadcast lobby state", e);
        }
    }

    /**
     * If all players are ready and minimum player count is satisfied, broadcast an "all_players_ready" event.
     *
     * @param lobbyId lobby to check
     */
    private void checkAllReady(Long lobbyId) {
        long ready = participantsRepo.countReadyPlayers(lobbyId);
        long total = participantsRepo.countByLobbyId(lobbyId);
        if (ready == total && total >= 2) {
            broadcastToLobby(lobbyId, Map.of("type", "all_players_ready"));
        }
    }

    /**
     * Transfer lobby ownership to another participant (first in the participant list).
     *
     * @param lobby the lobby entity whose owner is being changed
     */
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

    /**
     * Sends a message to all connected sessions in a lobby.
     *
     * @param lobbyId id of the lobby
     * @param message payload data to send (will be serialized to JSON)
     */
    public void broadcastToLobby(Long lobbyId, Map<String, Object> message) {
        Set<WebSocketSession> sessions = lobbySessions.get(lobbyId);
        if (sessions != null) sessions.forEach(s -> sendToSession(s, message));
    }

    /**
     * Send a JSON-serialized object to a specific WebSocket session.
     *
     * @param session target session
     * @param data    object to serialize and send
     */
    private void sendToSession(WebSocketSession session, Object data) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
            }
        } catch (IOException e) {
            log.error("Send error", e);
        }
    }

    /**
     * Send a standardized error payload to a session.
     *
     * @param session target session
     * @param error   human-readable error message
     * @param userId  the userId associated with the request (may be null)
     */
    private void sendError(WebSocketSession session, String error, Long userId) {
        sendToSession(session, Map.of("type", "error", "message", error, "userId", userId));
    }

    /**
     * Clean up session mappings and remove session from lobby tracking structures.
     *
     * @param session the session to remove
     * @param lobbyId the lobby id the session was associated with
     */
    private void cleanupSession(WebSocketSession session, Long lobbyId) {
        sessionInfo.remove(session.getId());
        Set<WebSocketSession> sessions = lobbySessions.get(lobbyId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) lobbySessions.remove(lobbyId);
        }
    }

    // ----------------------
    // WebSocket close / error lifecycle
    // ----------------------

    /**
     * Called when a connection is closed. If the session belonged to a lobby,
     * attempt to remove the participant and trigger leave logic.
     *
     * @param session the closed session
     * @param status  the close status
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        LobbySessionInfo info = sessionInfo.get(session.getId());
        if (info != null) handleLeave(session, info.userId());
        log.info("Lobby WS disconnected: {}", session.getId());
    }

    /**
     * Handles low-level transport errors for the WebSocket. Logs the error.
     *
     * @param session   the session that encountered the transport error
     * @param exception the exception that occurred
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Lobby WS transport error", exception);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    // ----------------------
    // Small helper types
    // ----------------------

    /**
     * Lightweight record storing which lobby and user a session belongs to.
     *
     * @param lobbyId id of the lobby
     * @param userId  id of the user
     */
    private record LobbySessionInfo(Long lobbyId, Long userId) {}
}
