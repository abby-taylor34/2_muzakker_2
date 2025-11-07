package com.mimicry.Lobbies;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Author: Abby Taylor and Anna Hlusak
 * Date: 10/03/2025, Edits: 11/6/2025
 *
 * LobbiesController acts as a RestController for intializing, editing, and deleting Lobbies objects
 * across our mySQL database. The Lobbies table is directly connected to the User table in the aspect of
 * the userId becoming the ownerId for the Lobbies object that is private in which they are assigned.
 */
@RestController
@RequestMapping("/lobbies")
public class LobbiesController {

    /**
     * In order for the repositories to work together, they must be truly initialized within the program to
     * exist and be able to be ran in the same application. This is done with the private final parameter
     * and the initialzation of a LobbiesController with each repository.
     *
     * In the future, this would look the same for each file that relates to each other in some way.
     * E.X.: com.mimicry.Beastiary would have Users table implemented this same way.
     *
     */
    private final UserRepository userRepository;
    private final LobbiesRepository lobbiesRepository;

    public LobbiesController(UserRepository userRepository, LobbiesRepository lobbiesRepository) {
        this.userRepository = userRepository;
        this.lobbiesRepository = lobbiesRepository;
    }

    /**
     * Create public lobby - returns basic info for WebSocket connection
     */
    @PostMapping("/public")
    public ResponseEntity<LobbyResponse> createPublicLobby(@RequestParam Long ownerId,
                                                           @RequestParam(required = false) String name) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (lobbiesRepository.existsByOwnerId(ownerId)) {
            return ResponseEntity.badRequest().build();
        }

        Lobbies lobby = new Lobbies();
        lobby.setOwnerId(ownerId);
        if (name != null) lobby.setName(name);

        lobbiesRepository.save(lobby);

        LobbyResponse response = new LobbyResponse(lobby);
        return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                .body(response);
    }

    /**
     * Create private lobby
     */
    @PostMapping("/private")
    public ResponseEntity<LobbyResponse> createPrivateLobby(@RequestParam Long ownerId,
                                                            @RequestParam(required = false) String name) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (lobbiesRepository.existsByOwnerId(ownerId)) {
            return ResponseEntity.badRequest().build();
        }

        Lobbies lobby = new Lobbies(ownerId);
        if (name != null) lobby.setName(name);

        lobbiesRepository.save(lobby);
        LobbyResponse response = new LobbyResponse(lobby);

        return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                .body(response);
    }

    /**
     * Browse public lobbies for joining
     */
    @GetMapping("/public")
    public List<LobbyResponse> getPublicLobbies() {
        return lobbiesRepository.findWaitingPublicLobbies().stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Get lobby by code (for pre-join validation)
     */
    @GetMapping("/code/{lobbyCode}")
    public ResponseEntity<LobbyResponse> getLobbyByCode(@PathVariable int lobbyCode) {
        return lobbiesRepository.findByLobbyCode(lobbyCode)
                .map(LobbyResponse::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get user's owned lobbies
     */
    @GetMapping("/owner/{ownerId}")
    public List<LobbyResponse> getLobbiesByOwner(@PathVariable Long ownerId) {
        return lobbiesRepository.findByOwnerId(ownerId)
                .stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Delete lobby by owner
     */
    @DeleteMapping("/{lobbyId}")
    public ResponseEntity<String> deleteLobby(@PathVariable Long lobbyId,
                                              @RequestParam Long ownerId) {
        Lobbies lobby = lobbiesRepository.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        if (!lobby.getOwnerId().equals(ownerId)) {
            return ResponseEntity.badRequest().body("Not authorized to delete this lobby");
        }

        if (lobby.getStatus() == Lobbies.LobbyStatus.IN_GAME) {
            return ResponseEntity.badRequest().body("Cannot delete lobby - game in progress");
        }

        lobbiesRepository.delete(lobby);
        return ResponseEntity.ok("Lobby deleted successfully");
    }

    // Simple response DTO
    public static class LobbyResponse {
        public final Long id;
        public final int lobbyCode;
        public final String name;
        public final boolean isPrivate;
        public final Long ownerId;
        public final int playerCount;
        public final int maxPlayers;
        public final Lobbies.LobbyStatus status;
        public final String createdAt;

        public LobbyResponse(Lobbies lobby) {
            this.id = lobby.getId();
            this.lobbyCode = lobby.getLobbyCode();
            this.name = lobby.getName();
            this.isPrivate = lobby.isPrivate();
            this.ownerId = lobby.getOwnerId();
            this.playerCount = lobby.getPlayerCount();
            this.maxPlayers = lobby.getMaxPlayers();
            this.status = lobby.getStatus();
            this.createdAt = lobby.getCreatedAt().toString();
        }
    }
}