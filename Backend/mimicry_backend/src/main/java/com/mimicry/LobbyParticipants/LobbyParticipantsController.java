package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyToGame.LobbyToGameService;
import com.mimicry.LobbyToGame.LobbyWebSocketHandler;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
    private final LobbyWebSocketHandler lobbyWebSocketHandler;
    private final LobbyToGameService lobbyToGameService;
    private final LobbiesRepository lobbiesRepo;
    private final UserRepository userRepo;

    /**
     * DTO for participant responses.
     */
    public record LobbyParticipantDTO(
            Long participantId,
            Long userId,
            String username,
            boolean ready,
            String characterDecal,
            boolean isOwner
    ) {}

    // ------------------------ JOIN LOBBY ------------------------

    @PostMapping("/join")
    public ResponseEntity<?> joinLobby(@RequestParam int lobbyCode, @RequestParam Long userId) {
        Lobbies lobby = lobbiesRepo.findByLobbyCode(lobbyCode)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        if (participantsRepo.countByLobbyId(lobby.getId()) >= 4)
            throw new IllegalStateException("Lobby is full");

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LobbyParticipants participant = new LobbyParticipants(lobby, user);
        participantsRepo.save(participant);

        String displayName = lobby.getName() != null && !lobby.getName().isBlank()
                ? lobby.getName()
                : "Lobby " + lobby.getLobbyCode();

        lobbyWebSocketHandler.broadcastToLobby(lobby.getId(), Map.of(
                "type", "player_joined",
                "userId", userId,
                "username", user.getUsername(),
                "participantId", participant.getId()
        ));

        lobbyWebSocketHandler.broadcastLobbyState(lobby.getId());

        return ResponseEntity.ok(Map.of(
                "message", "Successfully joined " + displayName,
                "participant", toDTO(participant)
        ));
    }

    // ------------------------ GET PARTICIPANTS ------------------------

    /**
     * Retrieves all participants for a given lobby.
     */
    @GetMapping("/lobby/{lobbyId}")
    public ResponseEntity<?> getLobbyParticipants(@PathVariable Long lobbyId) {
        Lobbies lobby = lobbiesRepo.findById(lobbyId)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));

        List<LobbyParticipantDTO> participants = participantsRepo.findByLobbyId(lobbyId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        String displayName = lobby.getName() != null && !lobby.getName().isBlank()
                ? lobby.getName()
                : "Lobby " + lobby.getLobbyCode();

        Map<String, Object> response = new HashMap<>();
        response.put("lobbyId", lobbyId);
        response.put("lobbyCode", lobby.getLobbyCode());
        response.put("lobbyName", displayName);
        response.put("status", lobby.getStatus());
        response.put("participantCount", participants.size());
        response.put("participants", participants);

        return ResponseEntity.ok(response);
    }

    // ------------------------ GET SPECIFIC PARTICIPANT ------------------------

    @GetMapping("/{participantId}")
    public ResponseEntity<LobbyParticipantDTO> getParticipant(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ------------------------ UPDATE READY STATE ------------------------

    @PutMapping("/{participantId}/ready")
    public ResponseEntity<LobbyParticipantDTO> setReadyStatus(
            @PathVariable Long participantId,
            @RequestParam boolean ready) {

        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participant.setReady(ready);
                    participantsRepo.save(participant);

                    // After updating readiness, check if lobby can start a game
                    Long lobbyId = participant.getLobby().getId();
                    lobbyToGameService.checkAndStartGameIfReady(lobbyId);

                    return participant;
                })
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ------------------------ UPDATE CHARACTER ------------------------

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

    // ------------------------ REMOVE PARTICIPANT ------------------------

    @DeleteMapping("/{participantId}")
    public ResponseEntity<Void> removeFromLobby(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participantsRepo.delete(participant);
                    System.out.println("Participant " + participant.getId() + " was removed from the lobby."); // <-- log message
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
    // ------------------------ USER CHECKS ------------------------

    @GetMapping("/user/{userId}/in-lobby")
    public boolean isUserInLobby(@PathVariable Long userId) {
        return participantsRepo.existsByUserId(userId);
    }

    @GetMapping("/user/{userId}/lobbies")
    public List<LobbyParticipantDTO> getUserLobbies(@PathVariable Long userId) {
        return participantsRepo.findByUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ------------------------ ALL LOBBIES + PARTICIPANTS ------------------------

    /**
     * Retrieves all lobbies with their participants,
     * showing player-chosen lobby names where available.
     */
    @GetMapping("/all/by-lobby")
    public ResponseEntity<?> getAllParticipantsGroupedByLobby() {
        List<Lobbies> lobbies = lobbiesRepo.findAll();

        List<Map<String, Object>> result = lobbies.stream().map(lobby -> {
            List<LobbyParticipantDTO> participants = participantsRepo.findByLobbyId(lobby.getId())
                    .stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());

            String displayName = lobby.getName() != null && !lobby.getName().isBlank()
                    ? lobby.getName()
                    : "Lobby " + lobby.getLobbyCode();

            Map<String, Object> lobbyData = new HashMap<>();
            lobbyData.put("lobbyCode", lobby.getLobbyCode());
            lobbyData.put("lobbyId", lobby.getId());
            lobbyData.put("lobbyName", displayName);
            lobbyData.put("status", lobby.getStatus());
            lobbyData.put("participantCount", participants.size());
            lobbyData.put("participants", participants);

            return lobbyData;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ------------------------ HELPER ------------------------

    private LobbyParticipantDTO toDTO(LobbyParticipants participant) {
        Lobbies lobby = participant.getLobby();
        User user = participant.getUser();

        return new LobbyParticipantDTO(
                participant.getId(),
                user.getId(),
                user.getUsername(),
                participant.isReady(),
                participant.getCharacterDecal(),
                lobby.getOwnerId() != null && lobby.getOwnerId().equals(user.getId())
        );
    }
}
