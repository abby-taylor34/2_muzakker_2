package com.mimicry.Lobbies;

import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsController;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller responsible for handling lobby-related operations.
 *
 * Provides endpoints for creating, retrieving, and deleting lobbies,
 * as well as fetching their associated player counts and statuses.
 */
@Slf4j
@RestController
@RequestMapping("/lobbies")
@RequiredArgsConstructor
public class LobbiesController {

    private final UserRepository userRepository;
    private final LobbiesRepository lobbiesRepository;
    private final LobbiesManager lobbiesManager;
    private final LobbyParticipantsRepository lobbyParticipantsRepository;

    /**
     * Creates a new PUBLIC lobby for a given owner.
     *
     * This endpoint is typically used when a player wants to host
     * a game that other users can freely join without an invitation code.
     *
     * Example request:
     * POST /lobbies/public?ownerId={ownerId}&name={lobbyName}
     *
     * @param ownerId the ID of the player creating the lobby
     * @param name an optional name for the lobby
     * @return a {@link ResponseEntity} containing the created {@link LobbyResponse}
     *         or an error message if creation fails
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

            // Create lobby
            Lobbies lobby = new Lobbies();
            lobby.setOwnerId(ownerId);
            if (name != null) lobby.setName(name);
            lobby.setPrivate(false);
            lobbiesRepository.save(lobby);

            LobbyParticipants ownerParticipant = new LobbyParticipants();
            ownerParticipant.setLobby(lobby);
            ownerParticipant.setUser(owner);
            lobbyParticipantsRepository.save(ownerParticipant);

            int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
            LobbyResponse response = new LobbyResponse(lobby, playerCount);

            return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                    .body(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Creates a new PRIVATE lobby for a given owner.
     *
     * Private lobbies require a code to join and are not visible
     * to other players in the public lobby list.
     *
     * Example request:
     * POST /lobbies/private?ownerId={ownerId}&name={lobbyName}
     *
     * @param ownerId the ID of the player creating the lobby
     * @param name an optional name for the lobby
     * @return a {@link ResponseEntity} containing the created {@link LobbyResponse}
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
        lobby.setPrivate(true);
        lobbiesRepository.save(lobby);

        LobbyParticipants ownerParticipant = new LobbyParticipants();
        ownerParticipant.setLobby(lobby);
        ownerParticipant.setUser(owner);
        lobbyParticipantsRepository.save(ownerParticipant);

        int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
        LobbyResponse response = new LobbyResponse(lobby, playerCount);

        return ResponseEntity.created(URI.create("/lobbies/" + lobby.getLobbyCode()))
                .body(response);
    }


    /**
     * Retrieves a list of all PUBLIC lobbies currently in a "waiting" state.
     *
     * This endpoint is typically called by the frontend to populate
     * a lobby browser or matchmaking screen.
     *
     * Example request:
     * GET /lobbies/public
     *
     * @return a list of {@link LobbyResponse} objects representing each lobby
     */
    @GetMapping("/public")
    public List<LobbyResponse> getPublicLobbies() {
        return lobbiesRepository.findWaitingPublicLobbies().stream()
                .map(lobby -> {
                    int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
                    return new LobbyResponse(lobby, playerCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a lobby by its unique lobby code.
     *
     * Example request:
     * GET /lobbies/code/{lobbyCode}
     *
     * @param lobbyCode the numeric lobby code used for joining
     * @return a {@link ResponseEntity} containing the {@link LobbyResponse}
     *         or a 404 if the lobby was not found
     */
    @GetMapping("/code/{lobbyCode}")
    public ResponseEntity<LobbyResponse> getLobbyByCode(@PathVariable int lobbyCode) {
        return lobbiesRepository.findByLobbyCode(lobbyCode)
                .map(lobby -> {
                    int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
                    return new LobbyResponse(lobby, playerCount);
                })
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retrieves all lobbies created by a specific user.
     *
     * Example request:
     * GET /lobbies/owner/{ownerId}
     *
     * @param ownerId the ID of the lobby owner
     * @return a list of {@link LobbyResponse} objects
     */
    @GetMapping("/owner/{ownerId}")
    public List<LobbyResponse> getLobbiesByOwner(@PathVariable Long ownerId) {
        return lobbiesRepository.findByOwnerId(ownerId)
                .stream()
                .map(lobby -> {
                    int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
                    return new LobbyResponse(lobby, playerCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Deletes a lobby by its ID if the requesting user is the lobby’s owner.
     *
     * Example request:
     * DELETE /lobbies/{lobbyId}?ownerId={ownerId}
     *
     * @param lobbyId the ID of the lobby to delete
     * @param ownerId the ID of the user requesting deletion
     * @return a {@link ResponseEntity} with the result message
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
     * Retrieves a list of all lobbies, both public and private.
     *
     * Example request:
     * GET /lobbies/all
     *
     * @return a list of {@link LobbyResponse} objects representing every lobby
     */
    @GetMapping("/all")
    public List<LobbyResponse> getAllLobbies() {
        return lobbiesRepository.findAll().stream()
                .map(lobby -> {
                    int playerCount = Math.toIntExact(lobbyParticipantsRepository.countByLobbyId(lobby.getId()));
                    return new LobbyResponse(lobby, playerCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * DTO class representing the serialized lobby information returned to clients.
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
        private List<Long> participantIds;

        public LobbyResponse(Lobbies lobby, int playerCount) {
            this.id = lobby.getId();
            this.lobbyCode = lobby.getLobbyCode();
            this.name = lobby.getName();
            this.isPrivate = lobby.isPrivate();
            this.ownerId = lobby.getOwnerId();
            this.playerCount = playerCount;
            this.maxPlayers = 4;
            this.status = lobby.getStatus();
            this.createdAt = lobby.getCreatedAt().toString();
            List<Long> ids = lobby.getParticipants().stream()
                    .map(p -> p.getUser().getId())
                    .collect(Collectors.toList());

            Collections.reverse(ids);

            this.participantIds = ids;


        }
    }

}
