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
 * Date: 10/03/2025, Edits: 11/06/2025
 *
 * <p><b>LobbiesController</b> is a REST controller responsible for managing {@link Lobbies}
 * objects in the database. It allows clients to create, retrieve, and delete both public
 * and private lobbies. Each lobby is associated with a {@link User} who owns it, and
 * ownership determines permission to delete or modify the lobby.</p>
 *
 * <p>This controller connects the {@link LobbiesRepository} and {@link UserRepository}
 * for full CRUD operations, ensuring that lobby ownership and player participation
 * are validated through existing database entities.</p>
 */
@RestController
@RequestMapping("/lobbies")
public class LobbiesController {

    private final UserRepository userRepository;
    private final LobbiesRepository lobbiesRepository;

    /**
     * Constructs a new LobbiesController with initialized repository dependencies.
     *
     * @param userRepository    Repository for user data access.
     * @param lobbiesRepository Repository for lobby data access.
     */
    public LobbiesController(UserRepository userRepository, LobbiesRepository lobbiesRepository) {
        this.userRepository = userRepository;
        this.lobbiesRepository = lobbiesRepository;
    }

    /**
     * Creates a new PUBLIC lobby for a given owner.
     * The lobby can be joined by any other users and returns
     * basic connection data for WebSocket setup.
     *
     * @param ownerId The ID of the user creating the lobby.
     * @param name    Optional name for the lobby.
     * @return A {@link ResponseEntity} containing a {@link LobbyResponse} with lobby data,
     *         or HTTP 400 if the owner already has an active lobby.
     */
    @PostMapping("/public")
    public ResponseEntity<?> createPublicLobby(@RequestParam Long ownerId,
                                                           @RequestParam(required = false) String name) {
        try {
            User owner = userRepository.findById(ownerId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (lobbiesRepository.existsByOwnerId(ownerId)) {
                return ResponseEntity.badRequest().body("User already owns a lobby.");
            }

            Lobbies lobby = new Lobbies();
            lobby.setOwnerId(ownerId);
            if (name != null) lobby.setName(name);

            lobbiesRepository.save(lobby);

            LobbyResponse response = new LobbyResponse(lobby);
            return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                    .body(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Creates a new PRIVATE lobby for a given owner.
     * The lobby can only be joined by invited players.
     *
     * @param ownerId The ID of the user creating the lobby.
     * @param name    Optional name for the lobby.
     * @return A {@link ResponseEntity} containing the new lobby information,
     *         or HTTP 400 if the owner already has an existing lobby.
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
     * Retrieves a list of all PUBLIC lobbies that are currently waiting
     * for players to join (i.e., not in progress).
     *
     * @return A list of {@link LobbyResponse} objects representing active public lobbies.
     */
    @GetMapping("/public")
    public List<LobbyResponse> getPublicLobbies() {
        return lobbiesRepository.findWaitingPublicLobbies().stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a lobby by its unique lobby code.
     * This endpoint is typically used for pre-join validation.
     *
     * @param lobbyCode The numeric lobby code.
     * @return A {@link ResponseEntity} containing the {@link LobbyResponse} if found,
     *         or HTTP 404 if no lobby exists with that code.
     */
    @GetMapping("/code/{lobbyCode}")
    public ResponseEntity<LobbyResponse> getLobbyByCode(@PathVariable int lobbyCode) {
        return lobbiesRepository.findByLobbyCode(lobbyCode)
                .map(LobbyResponse::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieves all lobbies created by a specific user.
     *
     * @param ownerId The ID of the lobby owner.
     * @return A list of {@link LobbyResponse} objects owned by the given user.
     */
    @GetMapping("/owner/{ownerId}")
    public List<LobbyResponse> getLobbiesByOwner(@PathVariable Long ownerId) {
        return lobbiesRepository.findByOwnerId(ownerId)
                .stream()
                .map(LobbyResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Deletes a lobby by its ID if the requesting user is the lobby’s owner.
     * The lobby cannot be deleted if a game is already in progress.
     *
     * @param lobbyId The ID of the lobby to delete.
     * @param ownerId The ID of the user requesting deletion.
     * @return A {@link ResponseEntity} containing a success or failure message.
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

    /**
     * A simple response DTO used to return lobby information
     * in a user-friendly and API-safe format.
     */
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

        /**
         * Constructs a {@code LobbyResponse} object from a {@link Lobbies} entity.
         *
         * @param lobby The lobby entity to convert.
         */
        public LobbyResponse(Lobbies lobby) {
            this.id = lobby.getId();
            this.lobbyCode = lobby.getLobbyCode();
            this.name = lobby.getName();
            this.isPrivate = lobby.isPrivate();
            this.ownerId = lobby.getOwnerId();
            this.playerCount = lobby.getPlayerCount();
            this.maxPlayers = 4;
            this.status = lobby.getStatus();
            this.createdAt = lobby.getCreatedAt().toString();
        }
    }
}
