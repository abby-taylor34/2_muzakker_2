//package com.mimicry.Lobbies;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mimicry.Game.Game;
//import com.mimicry.Game.GameRepository;
//import com.mimicry.GameParticipants.GameParticipants;
//import com.mimicry.GameParticipants.GameParticipantsRepository;
//import com.mimicry.LobbyParticipants.LobbyParticipants;
//import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
//import com.mimicry.Map.MapEntry;
//import com.mimicry.Map.MapRepository;
//import com.mimicry.User.User;
//import com.mimicry.User.UserRepository;
//import jakarta.websocket.*;
//import jakarta.websocket.server.PathParam;
//import jakarta.websocket.server.ServerEndpoint;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import java.io.IOException;
//import java.util.*;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.stream.Collectors;
//
///**
// * WebSocket endpoint for lobby/waiting-room interactions.
// *
// * Path: /lobby/{lobbyId}/{username}
// *
// * Message JSON format (client -> server):
// * {
// *   "type": "TOGGLE_READY" | "KICK" | "START" | "LEAVE",
// *   "payload": { ... }
// * }
// *
// * Server -> client events:
// * {
// *   "type": "LOBBY_STATE" | "PLAYER_JOINED" | "PLAYER_LEFT" | "PLAYER_READY_TOGGLED" | "PLAYER_KICKED"
// *   "payload": {...}
// * }
// *
// * MATCH_STARTED broadcast:
// * {
// *   "type": "MATCH_STARTED",
// *   "payload": { "gameId": 123, "mapId": 5 }
// * }
// */
//@ServerEndpoint("/lobby/{lobbyId}/{username}")
//@Component
//public class LobbyServer {
//    private static final Logger log = LoggerFactory.getLogger(LobbyServer.class);
//    private static final ObjectMapper mapper = new ObjectMapper();
//
//    // lobbyId -> (username -> Session)
//    private static final Map<String, Map<String, Session>> lobbySessions = new ConcurrentHashMap<>();
//
//    // Repositories injected statically (same pattern as NotificationsServer)
//    private static LobbiesRepository lobbiesRepository;
//    private static LobbyParticipantsRepository lobbyParticipantsRepository;
//    private static UserRepository userRepository;
//    private static MapRepository mapRepository;
//    private static GameRepository gameRepository;
//    private static GameParticipantsRepository gameParticipantsRepository;
//
//    @Autowired
//    public void setLobbiesRepository(LobbiesRepository repo) { LobbyServer.lobbiesRepository = repo; }
//    @Autowired
//    public void setLobbyParticipantsRepository(LobbyParticipantsRepository repo) { LobbyServer.lobbyParticipantsRepository = repo; }
//    @Autowired
//    public void setUserRepository(UserRepository repo) { LobbyServer.userRepository = repo; }
//    @Autowired
//    public void setMapRepository(MapRepository repo) { LobbyServer.mapRepository = repo; }
//    @Autowired
//    public void setGameRepository(GameRepository repo) { LobbyServer.gameRepository = repo; }
//    @Autowired
//    public void setGameParticipantsRepository(GameParticipantsRepository repo) { LobbyServer.gameParticipantsRepository = repo; }
//
//    // ---- WebSocket lifecycle ----
//
//    @OnOpen
//    public void onOpen(Session session,
//                       @PathParam("lobbyId") String lobbyId,
//                       @PathParam("username") String username) throws IOException {
//        log.info("[lobby:onOpen] lobby={}, user={}", lobbyId, username);
//
//        // prevent duplicate username in same lobby
//        lobbySessions.putIfAbsent(lobbyId, new ConcurrentHashMap<>());
//        Map<String, Session> sessions = lobbySessions.get(lobbyId);
//
//        if (sessions.containsKey(username)) {
//            session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"payload\":\"Username already connected in this lobby\"}");
//            session.close();
//            return;
//        }
//
//        sessions.put(username, session);
//
//        // persist participant (create LobbyParticipants row if not exists)
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            Lobbies lobby = lobbiesRepository.findById((long) lid).orElseThrow(() -> new RuntimeException("Lobby not found"));
//
//            // If user exists in DB, skip create; else create new LobbyParticipants and increment lobby.playerCount
//            Optional<User> uOpt = userRepository.findByUsername(username);
//            User user = uOpt.orElseThrow(() -> new RuntimeException("User not found"));
//
//            boolean exists = lobbyParticipantsRepository.existsByLobby_IdAndUser_Id(lid, user.getId());
//            if (!exists) {
//                LobbyParticipants p = new LobbyParticipants(lobby, user);
//                lobbyParticipantsRepository.save(p);
//                lobby.addPlayer();
//                lobbiesRepository.save(lobby);
//            }
//
//            broadcastLobbyState(lobbyId);
//            broadcastToLobby(lobbyId, Map.of("type", "PLAYER_JOINED", "payload", Map.of("username", username)));
//        } catch (Exception e) {
//            log.error("onOpen error: {}", e.getMessage(), e);
//            // send error but keep session open for debugging
//            session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"payload\":\"Failed to join lobby: " + e.getMessage() + "\"}");
//        }
//    }
//
//    @OnClose
//    public void onClose(Session session,
//                        @PathParam("lobbyId") String lobbyId,
//                        @PathParam("username") String username) {
//        log.info("[lobby:onClose] lobby={}, user={}", lobbyId, username);
//
//        Map<String, Session> sessions = lobbySessions.get(lobbyId);
//        if (sessions != null) sessions.remove(username);
//
//        // remove participant from DB (or mark left)
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            Optional<LobbyParticipants> pOpt = lobbyParticipantsRepository.findByLobby_IdAndUser_Id(lid, findUserIdByUsername(username));
//            if (pOpt.isPresent()) {
//                LobbyParticipants p = pOpt.get();
//                // you might prefer to keep history; here we delete to reflect "left"
//                lobbyParticipantsRepository.delete(p);
//                // update lobby count
//                Lobbies lobby = lobbiesRepository.findById((long) lid).orElseThrow(() -> new RuntimeException("Lobby not found"));
//                lobby.removePlayer();
//                lobbiesRepository.save(lobby);
//            }
//        } catch (Exception e) {
//            log.warn("onClose cleanup failed: {}", e.getMessage());
//        }
//
//        broadcastToLobby(lobbyId, Map.of("type", "PLAYER_LEFT", "payload", Map.of("username", username)));
//        broadcastLobbyState(lobbyId);
//    }
//
//    @OnMessage
//    public void onMessage(Session session,
//                          @PathParam("lobbyId") String lobbyId,
//                          @PathParam("username") String username,
//                          String message) {
//        log.info("[lobby:onMessage] lobby={}, user={}, msg={}", lobbyId, username, message);
//
//        try {
//            Map<String, Object> msg = mapper.readValue(message, Map.class);
//            String type = (String) msg.get("type");
//            Map<String, Object> payload = (Map<String, Object>) msg.getOrDefault("payload", Map.of());
//
//            switch (type) {
//                case "TOGGLE_READY" -> handleToggleReady(lobbyId, username, (Boolean) payload.getOrDefault("isReady", false));
//                case "START" -> handleStartRequest(lobbyId, username);
//                case "KICK" -> handleKick(lobbyId, username, (String) payload.get("targetUsername"));
//                case "LEAVE" -> handleLeave(lobbyId, username);
//                default -> session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"payload\":\"Unknown message type\"}");
//            }
//        } catch (Exception e) {
//            log.error("onMessage error: {}", e.getMessage(), e);
//            try {
//                session.getBasicRemote().sendText("{\"type\":\"ERROR\",\"payload\":\"" + e.getMessage() + "\"}");
//            } catch (IOException ignored) {}
//        }
//    }
//
//    @OnError
//    public void onError(Session session,
//                        @PathParam("lobbyId") String lobbyId,
//                        @PathParam("username") String username,
//                        Throwable throwable) {
//        log.error("[lobby:onError] lobby={}, user={}, error={}", lobbyId, username, throwable.getMessage(), throwable);
//    }
//
//    // ---- message handlers ----
//
//    private void handleToggleReady(String lobbyId, String username, boolean isReady) {
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            Long userId = findUserIdByUsername(username);
//            LobbyParticipants p = lobbyParticipantsRepository.findByLobby_IdAndUser_Id(lid, userId)
//                    .orElseThrow(() -> new RuntimeException("Participant not found"));
//
//            p.setReady(isReady);
//            lobbyParticipantsRepository.save(p);
//
//            broadcastToLobby(lobbyId, Map.of("type", "PLAYER_READY_TOGGLED", "payload", Map.of("username", username, "isReady", isReady)));
//            broadcastLobbyState(lobbyId);
//
//            // If everyone ready -> auto start (you wanted auto-start when all ready)
//            if (everyoneReady(lid)) {
//                startMatch(lid);
//            }
//        } catch (Exception e) {
//            log.error("toggleReady failed: {}", e.getMessage(), e);
//        }
//    }
//
//    private void handleStartRequest(String lobbyId, String username) {
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            Lobbies lobby = lobbiesRepository.findById((long) lid).orElseThrow(() -> new RuntimeException("Lobby not found"));
//            // only owner may manually start (this matches spec: admin control)
//            if (lobby.getOwnerId() == null) throw new RuntimeException("No owner set");
//            Optional<User> ownerUser = userRepository.findById(lobby.getOwnerId());
//            if (ownerUser.isEmpty() || !ownerUser.get().getUsername().equals(username)) {
//                throw new RuntimeException("Only lobby owner can start the match");
//            }
//            // re-verify readiness/min players before starting
//            startMatch(lid);
//        } catch (Exception e) {
//            log.error("startRequest failed: {}", e.getMessage(), e);
//            broadcastToLobby(lobbyId, Map.of("type", "START_FAILED", "payload", e.getMessage()));
//        }
//    }
//
//    private void handleKick(String lobbyId, String requesterUsername, String targetUsername) {
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            // verify requester is owner
//            Lobbies lobby = lobbiesRepository.findById((long) lid).orElseThrow(() -> new RuntimeException("Lobby not found"));
//            Optional<User> ownerUser = userRepository.findById(lobby.getOwnerId());
//            if (ownerUser.isEmpty() || !ownerUser.get().getUsername().equals(requesterUsername)) {
//                throw new RuntimeException("Only owner can kick");
//            }
//            // remove target from DB and sessions
//            Long targetId = findUserIdByUsername(targetUsername);
//            LobbyParticipants target = lobbyParticipantsRepository.findByLobby_IdAndUser_Id(lid, targetId)
//                    .orElseThrow(() -> new RuntimeException("Target not in lobby"));
//            lobbyParticipantsRepository.delete(target);
//            // update lobby count
//            lobby.removePlayer();
//            lobbiesRepository.save(lobby);
//
//            // close session if present
//            Map<String, Session> sessions = lobbySessions.get(lobbyId);
//            if (sessions != null && sessions.containsKey(targetUsername)) {
//                Session s = sessions.get(targetUsername);
//                try { s.getBasicRemote().sendText(mapper.writeValueAsString(Map.of("type", "KICKED", "payload", "You were kicked"))); }
//                catch (Exception ignored) {}
//                try { s.close(); } catch (IOException ignored) {}
//                sessions.remove(targetUsername);
//            }
//
//            broadcastToLobby(lobbyId, Map.of("type", "PLAYER_KICKED", "payload", Map.of("username", targetUsername)));
//            broadcastLobbyState(lobbyId);
//        } catch (Exception e) {
//            log.error("kick failed: {}", e.getMessage(), e);
//            broadcastToLobby(lobbyId, Map.of("type", "ERROR", "payload", e.getMessage()));
//        }
//    }
//
//    private void handleLeave(String lobbyId, String username) {
//        try {
//            int lid = Integer.parseInt(lobbyId);
//            Long userId = findUserIdByUsername(username);
//            Optional<LobbyParticipants> pOpt = lobbyParticipantsRepository.findByLobby_IdAndUser_Id(lid, userId);
//            pOpt.ifPresent(p -> {
//                lobbyParticipantsRepository.delete(p);
//                Lobbies lobby = lobbiesRepository.findById((long) lid).orElseThrow();
//                lobby.removePlayer();
//                lobbiesRepository.save(lobby);
//            });
//
//            // remove session
//            Map<String, Session> sessions = lobbySessions.get(lobbyId);
//            if (sessions != null) sessions.remove(username);
//
//            broadcastToLobby(lobbyId, Map.of("type", "PLAYER_LEFT", "payload", Map.of("username", username)));
//            broadcastLobbyState(lobbyId);
//        } catch (Exception e) {
//            log.error("leave failed: {}", e.getMessage(), e);
//        }
//    }
//
//    // ---- start match flow ----
//    private synchronized void startMatch(int lobbyId) {
//        try {
//            Lobbies lobby = lobbiesRepository.findById((long) lobbyId).orElseThrow(() -> new RuntimeException("Lobby not found"));
//            List<LobbyParticipants> parts = lobbyParticipantsRepository.findByLobby_Id(lobbyId);
//
//            // verify min players and readiness
//            final int MIN_PLAYERS = 2;
//            if (parts.size() < MIN_PLAYERS) {
//                broadcastToLobby(String.valueOf(lobbyId), Map.of("type","START_FAILED","payload","Not enough players"));
//                return;
//            }
//            boolean allReady = parts.stream().allMatch(LobbyParticipants::isReady);
//            if (!allReady) {
//                broadcastToLobby(String.valueOf(lobbyId), Map.of("type","START_FAILED","payload","Not all ready"));
//                return;
//            }
//
//            // lock lobby
//            lobby.setStatus(Lobbies.LobbyStatus.STARTING);
//            lobbiesRepository.save(lobby);
//            broadcastToLobby(String.valueOf(lobbyId), Map.of("type","LOBBY_LOCKED","payload",""));
//
//            // choose random map
//            List<MapEntry> maps = mapRepository.findAll();
//            if (maps.isEmpty()) {
//                broadcastToLobby(String.valueOf(lobbyId), Map.of("type","START_FAILED","payload","No maps available"));
//                lobby.setStatus(Lobbies.LobbyStatus.WAITING);
//                lobbiesRepository.save(lobby);
//                return;
//            }
//            Random rnd = new Random();
//            MapEntry chosen = maps.get(rnd.nextInt(maps.size()));
//
//            // create Game row
//            Game game = new Game();
//            game.setLobby(lobby);
//            // game.setMapId(chosen.getId()); // ensure Game entity has mapId
//            game.setStatus(com.mimicry.Game.GameStatus.PENDING);
//            Game savedGame = gameRepository.save(game);
//
//            // copy participants into GameParticipants
//            List<GameParticipants> gpList = parts.stream()
//                    .map(lp -> new GameParticipants(savedGame, lp.getUser()))
//                    .collect(Collectors.toList());
//            gameParticipantsRepository.saveAll(gpList);
//
//            // mark lobby IN_GAME
//            lobby.setStatus(Lobbies.LobbyStatus.IN_GAME);
//            lobbiesRepository.save(lobby);
//
//            // broadcast MATCH_STARTED (mapId included though clients will wait for game load)
//            broadcastToLobby(String.valueOf(lobbyId), Map.of("type","MATCH_STARTED","payload", Map.of("gameId", savedGame.getGameId(), "mapId", chosen.getId())));
//
//            // close all lobby sessions (force clients to reconnect to /game/{gameId}/{username})
//            Map<String, Session> sessions = lobbySessions.remove(String.valueOf(lobbyId));
//            if (sessions != null) {
//                sessions.forEach((user, s) -> {
//                    try {
//                        s.getBasicRemote().sendText(mapper.writeValueAsString(Map.of("type","CLOSE","payload","Lobby closed; connect to /game/" + savedGame.getGameId() + "/{username}")));
//                        s.close();
//                    } catch (IOException e) {
//                        log.warn("failed to close session for user {}", user);
//                    }
//                });
//            }
//        } catch (Exception e) {
//            log.error("startMatch failed: {}", e.getMessage(), e);
//            broadcastToLobby(String.valueOf(lobbyId), Map.of("type","START_FAILED","payload", e.getMessage()));
//        }
//    }
//
//    // ---- helpers ----
//
//    private boolean everyoneReady(int lobbyId) {
//        List<LobbyParticipants> parts = lobbyParticipantsRepository.findByLobby_Id(lobbyId);
//        if (parts.size() < 2) return false;
//        return parts.stream().allMatch(LobbyParticipants::isReady);
//    }
//
//    private void broadcastLobbyState(String lobbyId) {
//        try {
//            List<LobbyParticipants> parts = lobbyParticipantsRepository.findByLobby_Id(Integer.parseInt(lobbyId));
//            // List<Map<String,Object>> players = parts.stream().map(p -> Map.of(
//            //        "username", p.getUser().getUsername(),
//            //        "isReady", p.isReady()
//            // )).collect(Collectors.toList());
//
//            Map<String,Object> payload = Map.of(
//            //        "playerCount", players.size(),
//            //        "players", players
//            );
//            broadcastToLobby(lobbyId, Map.of("type", "LOBBY_STATE", "payload", payload));
//        } catch (Exception e) {
//            log.warn("broadcastLobbyState failed: {}", e.getMessage());
//        }
//    }
//
//    private void broadcastToLobby(String lobbyId, Object obj) {
//        try {
//            String json = mapper.writeValueAsString(obj);
//            Map<String, Session> sessions = lobbySessions.get(lobbyId);
//            if (sessions == null) return;
//            sessions.values().forEach(s -> {
//                try {
//                    if (s.isOpen()) s.getBasicRemote().sendText(json);
//                } catch (IOException e) {
//                    log.warn("broadcast send failed: {}", e.getMessage());
//                }
//            });
//        } catch (Exception e) {
//            log.error("broadcastToLobby error: {}", e.getMessage(), e);
//        }
//    }
//
//    private Long findUserIdByUsername(String username) {
//        Optional<User> u = userRepository.findByUsername(username);
//        if (u.isEmpty()) throw new RuntimeException("User not found: " + username);
//        return u.get().getId();
//    }
//}
