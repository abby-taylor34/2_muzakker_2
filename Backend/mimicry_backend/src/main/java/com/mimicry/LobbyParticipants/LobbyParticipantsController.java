package com.mimicry.LobbyParticipants;

import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lobby-participants")
@RequiredArgsConstructor
public class LobbyParticipantsController {

    private final LobbyParticipantsRepository participantsRepo;
    private final LobbiesRepository lobbiesRepo;
    private final UserRepository userRepo;

    // DTO for responses
    public record LobbyParticipantDTO(
            Long participantId,
            Long userId,
            String username,
            Long lobbyId,
            String lobbyName,
            boolean isReady,
            String characterDecal,
            boolean isOwner
    ) {}

    // Get all participants for a lobby
    @GetMapping("/lobby/{lobbyId}")
    public List<LobbyParticipantDTO> getLobbyParticipants(@PathVariable Long lobbyId) {
        return participantsRepo.findByLobbyId(lobbyId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Get specific participant
    @GetMapping("/{participantId}")
    public ResponseEntity<LobbyParticipantDTO> getParticipant(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Set ready status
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

    // Set character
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

    // Remove participant from lobby
    @DeleteMapping("/{participantId}")
    public ResponseEntity<Void> removeFromLobby(@PathVariable Long participantId) {
        return participantsRepo.findById(participantId)
                .map(participant -> {
                    participantsRepo.delete(participant);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Check if user is in any lobby
    @GetMapping("/user/{userId}/in-lobby")
    public boolean isUserInLobby(@PathVariable Long userId) {
        return participantsRepo.existsByUserId(userId);
    }

    // Get all lobbies a user is in
    @GetMapping("/user/{userId}/lobbies")
    public List<LobbyParticipantDTO> getUserLobbies(@PathVariable Long userId) {
        return participantsRepo.findByUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Helper method to convert to DTO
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