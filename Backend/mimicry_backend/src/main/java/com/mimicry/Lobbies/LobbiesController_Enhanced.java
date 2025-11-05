package com.mimicry.Lobbies;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API for lobby browsing and creation only.
 * All real-time interactions are handled via WebSocket.
 *
 * ARCHITECTURE:
 * - REST (this controller): Used for initial lobby creation and browsing
 * - WebSocket (LobbyWebSocketController): Used for waiting room interactions
 *
 * FLOW:
 * 1. User creates or finds lobby via REST endpoints
 * 2. Frontend gets lobbyId and lobbyCode
 * 3. Frontend connects to WebSocket using lobbyId
 * 4. User joins waiting room via WebSocket /app/lobby/join
 * 5. All waiting room interactions happen via WebSocket
 *
 * Author: Anna Hlusak
 */
@RestController
@RequestMapping("/lobbies")
public class LobbiesController_Enhanced {

    private final UserRepository userRepository;
    private final LobbiesRepository lobbiesRepository;

    public LobbiesController_Enhanced(UserRepository userRepository, LobbiesRepository lobbiesRepository) {
        this.userRepository = userRepository;
        this.lobbiesRepository = lobbiesRepository;
    }

    /**
     * Creates a new PUBLIC lobby.
     * After creation, frontend should connect WebSocket and call /app/lobby/join
     *
     * POST http://localhost:8080/lobbies/{ownerId}
     *
     * @return ResponseEntity with lobby details (id, lobbyCode)
     */
    @PostMapping("/{ownerId}")
    public ResponseEntity<LobbyResponse> createPublicLobby(@PathVariable Long ownerId,
                                                           @RequestBody(required = false) CreateLobbyRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if user already owns a lobby
        if (lobbiesRepository.existsByOwnerId(ownerId)) {
            return ResponseEntity.badRequest().build();
        }

        Lobbies newLobby = new Lobbies();
        newLobby.setPrivate(false);
        newLobby.setOwnerId(ownerId);

        if (request != null && request.getName() != null) {
            newLobby.setName(request.getName());
        }

        lobbiesRepository.save(newLobby);

        LobbyResponse response = new LobbyResponse(newLobby);
        return ResponseEntity.created(URI.create("/lobbies/" + newLobby.getLobbyCode()))
                .body(response);
    }

    /**
     * Creates a new PRIVATE lobby.
     * Returns lobbyCode that owner can share with friends.
     * After creation, frontend should connect WebSocket and call /app/lobby/join
     *
     * POST http://localhost:8080/lobbies/private/{ownerId}
     */
    @PostMapping("/private/{ownerId}")
    public ResponseEntity<LobbyResponse> createPrivateLobby(@PathVariable Long ownerId,
                                                            @RequestBody(required = false) CreateLobbyRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (lobbiesRepository.existsByOwnerId(ownerId)) {
            return ResponseEntity.badRequest().build();
        }

        Lobbies lobby = new Lobbies(owner.getId(), true);

        if (request != null && request.getName() != null) {
            lobby.setName(request.getName());
        }

        lobbiesRepository.save(lobby);

        LobbyResponse response = new LobbyResponse(lobby);
        return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                .body(response);
    }

    /**
     * Browse all public lobbies that are waiting for players.
     * Used for lobby browser UI.
     *
     * GET http://localhost:8080/lobbies
     */
    @GetMapping
    public ResponseEntity<List<LobbyResponse>> getAllPublicLobbies() {
        List<LobbyResponse> publicLobbies = lobbiesRepository.findAll().stream()
                .filter(lobby -> !lobby.isPrivate() &&
                        lobby.getStatus() == Lobbies.LobbyStatus.WAITING)
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(publicLobbies);
    }

    /**
     * Get specific lobby by code.
     * Used to verify lobby exists before joining via WebSocket.
     *
     * GET http://localhost:8080/lobbies/{lobbyCode}
     */
    @GetMapping("/{lobbyCode}")
    public ResponseEntity<LobbyResponse> getLobbyByCode(@PathVariable int lobbyCode) {
        return lobbiesRepository.findByLobbyCode(lobbyCode)
                .map(LobbyResponse::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all lobbies owned by a specific user (public or private).
     * Used for "My Lobbies" view.
     *
     * GET http://localhost:8080/lobbies/owner/{ownerId}
     */
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<LobbyResponse>> getLobbyByOwner(@PathVariable Long ownerId) {
        List<LobbyResponse> ownedLobbies = lobbiesRepository.findByOwnerId(ownerId).stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ownedLobbies);
    }

    /**
     * Get all lobbies (admin/debug endpoint).
     *
     * GET http://localhost:8080/lobbies/all
     */
    @GetMapping("/all")
    public ResponseEntity<List<LobbyResponse>> getAllLobbies() {
        List<LobbyResponse> allLobbies = lobbiesRepository.findAll().stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(allLobbies);
    }

    /**
     * Delete a lobby by owner.
     * Should only be used if owner wants to cancel before game starts.
     *
     * DELETE http://localhost:8080/lobbies/{ownerId}
     */
    @DeleteMapping("/{ownerId}")
    public ResponseEntity<String> deleteLobby(@PathVariable Long ownerId) {
        Lobbies lobby = lobbiesRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new RuntimeException("No lobby found for owner"));

        // Only allow deletion if game hasn't started
        if (lobby.getStatus() == Lobbies.LobbyStatus.IN_GAME ||
                lobby.getStatus() == Lobbies.LobbyStatus.COMPLETED) {
            return ResponseEntity.badRequest()
                    .body("Cannot delete lobby - game already started or completed");
        }

        lobbiesRepository.delete(lobby);
        return ResponseEntity.ok("Lobby deleted successfully");
    }

    /**
     * Mass delete for testing only. Should be disabled in production.
     *
     * DELETE http://localhost:8080/lobbies/masswipe
     */
    @DeleteMapping("/masswipe")
    public ResponseEntity<String> deleteAllLobbies() {
        lobbiesRepository.deleteAll();
        return ResponseEntity.ok("All lobbies deleted");
    }

    // DTOs for request/response
    public static class CreateLobbyRequest {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public static class LobbyResponse {
        private final Long id;
        private final Integer lobbyCode;
        private final String name;
        private final boolean isPrivate;
        private final Long ownerId;
        private final Integer currentPlayerCount;
        private final Integer maxPlayers;
        private final Lobbies.LobbyStatus status;
        private final String createdAt;

        public LobbyResponse(Lobbies lobby) {
            this.id = lobby.getId();
            this.lobbyCode = lobby.getLobbyCode();
            this.name = lobby.getName();
            this.isPrivate = lobby.isPrivate();
            this.ownerId = lobby.getOwnerId();
            this.currentPlayerCount = lobby.getCurrentPlayerCount();
            this.maxPlayers = lobby.getMaxPlayers();
            this.status = lobby.getStatus();
            this.createdAt = lobby.getCreatedAt().toString();
        }

        // Getters
        public Long getId() { return id; }
        public Integer getLobbyCode() { return lobbyCode; }
        public String getName() { return name; }
        public boolean isPrivate() { return isPrivate; }
        public Long getOwnerId() { return ownerId; }
        public Integer getCurrentPlayerCount() { return currentPlayerCount; }
        public Integer getMaxPlayers() { return maxPlayers; }
        public Lobbies.LobbyStatus getStatus() { return status; }
        public String getCreatedAt() { return createdAt; }
    }
}