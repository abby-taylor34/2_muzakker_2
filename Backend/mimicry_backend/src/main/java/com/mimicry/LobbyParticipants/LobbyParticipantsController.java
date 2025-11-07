package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Anna Hlusak
 * Date: 10/03/2025
 *
 * LobbyParticipantsController provides REST endpoints for managing
 * player participation within lobbies. This includes retrieving participants,
 * setting readiness or character selections, and managing join/leave operations.
 *
 * The controller directly interacts with {@link LobbyParticipantsRepository},
 * {@link LobbiesRepository}, and {@link UserRepository} to persist and retrieve
 * participant-related data across the system.
 *
 * Endpoints follow RESTful conventions under the base path {@code /api/lobby-participants}.
 */
@RestController
@RequestMapping("/api/lobby-participants")
@RequiredArgsConstructor
public class LobbyParticipantsController {

    private final LobbyParticipantsRepository participantsRepo;
    private final LobbiesRepository lobbiesRepo;
    private final UserRepository userRepo;

    /**
     * Data Transfer Object representing a participant in a lobby, returned in API responses.
     *
     * @param participantId The unique identifier of the participant record.
     * @param userId The user's unique identifier.
     * @param username The participant’s username.
     * @param lobbyId The lobby’s unique identifier.
     * @param lobbyName The name of the lobby.
     * @param ready Whether the participant is marked as ready.
     * @param characterDecal The selected character decal or avatar.
     * @param isOwner Whether the participant is the owner of the lobby.
     */
    public record LobbyParticipantDTO(
            Long participantId,
            Long userId,
            String username,
            Long lobbyId,
            String lobbyName,
            boolean ready,
            String characterDecal,
            boolean isOwner
    ) {}

    @PostMapping("/join")
    public ResponseEntity<?> joinLobby(@RequestParam int lobbyCode, @RequestParam Long userId) {
        Lobbies lobby = lobbiesRepo.findByLobbyCode(lobbyCode)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        if (participantsRepo.countByLobbyId(lobby.getId()) >= 4)
            throw new IllegalStateException("Lobby full");

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LobbyParticipants participant = new LobbyParticipants(lobby, user);
        participantsRepo.save(participant);

        return ResponseEntity.ok(Map.of(
                "message", "Successfully joined lobby " + lobby.getName(),
                "participant", toDTO(participant)
        ));
    }

    @GetMapping("/lobby/{lobbyId}")
    public ResponseEntity<?> getLobbyParticipants(@PathVariable Long lobbyId) {
        List<LobbyParticipantDTO> participants = participantsRepo.findByLobbyId(lobbyId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "lobbyId", lobbyId,
                "participantCount", participants.size(),
                "participants", participants
        ));
    }

    /**
     * Retrieves a specific participant by their participant ID.
     *
     * @param participantId The unique ID of the participant.
     * @return A {@link ResponseEntity} containing the participant DTO if found, or 404 otherwise.
     */
    @GetMapping("/{participantId}")
    public ResponseEntity<LobbyParticipantDTO> getParticipant(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates the readiness status of a participant.
     *
     * @param participantId The participant’s ID.
     * @param ready The new ready state (true/false).
     * @return The updated participant DTO, or 404 if not found.
     */
    @PutMapping("/{participantId}/ready")
    public ResponseEntity<LobbyParticipantDTO> setReadyStatus(
            @PathVariable Long participantId,
            @RequestParam boolean ready) {
        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participant.setReady(ready);
                    return participantsRepo.save(participant);
                })
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates the selected character decal for a participant.
     *
     * @param participantId The participant’s ID.
     * @param character The new character decal or identifier.
     * @return The updated participant DTO, or 404 if not found.
     */
    @PutMapping("/{participantId}/character")
    public ResponseEntity<LobbyParticipantDTO> setCharacter(
            @PathVariable Long participantId,
            @RequestParam String character) {
        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participant.setCharacterDecal(character);
                    return participantsRepo.save(participant);
                })
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Removes a participant from their current lobby.
     *
     * @param participantId The participant’s unique ID.
     * @return {@code 200 OK} if successfully removed, {@code 404 Not Found} otherwise.
     */
    @DeleteMapping("/{participantId}")
    public ResponseEntity<Void> removeFromLobby(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participantsRepo.delete(participant);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Checks if a specific user is currently in any lobby.
     *
     * @param userId The user’s unique ID.
     * @return {@code true} if the user is in a lobby, {@code false} otherwise.
     */
    @GetMapping("/user/{userId}/in-lobby")
    public boolean isUserInLobby(@PathVariable Long userId) {
        return participantsRepo.existsByUserId(userId);
    }

    /**
     * Retrieves all lobbies that a user is currently part of.
     *
     * @param userId The user’s unique ID.
     * @return A list of {@link LobbyParticipantDTO} objects representing the user’s lobby memberships.
     */
    @GetMapping("/user/{userId}/lobbies")
    public List<LobbyParticipantDTO> getUserLobbies(@PathVariable Long userId) {
        return participantsRepo.findByUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Helper method for converting a {@link LobbyParticipants} entity into a {@link LobbyParticipantDTO}.
     *
     * @param participant The {@link LobbyParticipants} entity to convert.
     * @return The corresponding {@link LobbyParticipantDTO}.
     */
    private LobbyParticipantDTO toDTO(LobbyParticipants participant) {
        Lobbies lobby = participant.getLobby();
        User user = participant.getUser();

        return new LobbyParticipantDTO(
                participant.getId(),
                user.getId(),
                user.getUsername(),
                lobby.getId(),
                lobby.getName(),
                participant.isReady(),
                participant.getCharacterDecal(),
                lobby.getOwnerId() != null && lobby.getOwnerId().equals(user.getId())
        );
    }
}