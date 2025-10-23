package com.mimicry.Friendship;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/friendship")
public class FriendshipController {

    @Autowired
    private FriendshipService friendshipService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    /**
     * Send friend request to targetId (current authenticated user is requester).
     * POST /friendship/request/{targetId}
     */
    @PostMapping("/request/{targetId}")
    public ResponseEntity<?> sendRequest(Principal principal, @PathVariable Long targetId) {
        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        try {
            Friendship created = friendshipService.sendRequest(me.getId(), targetId);

            FriendshipResponseDTO dto = toDTO(created, me.getId());
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    /**
     * Accept friend request where requesterId is the user who sent it.
     * Only the receiver (authenticated user) may accept.
     * POST /friendship/accept/{requesterId}
     */
    @PostMapping("/accept/{requesterId}")
    public ResponseEntity<?> acceptRequest(Principal principal, @PathVariable Long requesterId) {
        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        // find the pending Friendship by requester and receiver (me)
        Optional<Friendship> opt = userRepository.findById(requesterId)
                .flatMap(requester -> friendshipService.findByRequesterAndReceiver(requester.getId(), me.getId()));

        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body("No pending request from that user.");
        }

        Friendship f = opt.get();
        try {
            Friendship accepted = friendshipService.acceptRequest(f.getId(), me.getId());
            return ResponseEntity.ok(toDTO(accepted, me.getId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Reject friend request (deletes the pending row). Only receiver may reject.
     * POST /friendship/reject/{requesterId}
     */
    @PostMapping("/reject/{requesterId}")
    public ResponseEntity<?> rejectRequest(Principal principal, @PathVariable Long requesterId) {
        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        Optional<Friendship> opt = userRepository.findById(requesterId)
                .flatMap(requester -> friendshipService.findByRequesterAndReceiver(requester.getId(), me.getId()));

        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body("No pending request from that user.");
        }

        friendshipService.rejectRequest(opt.get().getId(), me.getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Unfriend an existing accepted friend.
     * DELETE /friendship/unfriend/{friendId}
     * (friendId = the other user's id)
     */
    @DeleteMapping("/unfriend/{friendId}")
    public ResponseEntity<?> unfriend(Principal principal, @PathVariable Long friendId) {
        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        // find accepted friendship between me and friendId (either direction)
        Optional<Friendship> accepted = userRepository.findById(friendId)
                .flatMap(other -> friendshipService.findAcceptedBetween(me.getId(), other.getId()));

        if (accepted.isEmpty()) {
            return ResponseEntity.badRequest().body("You are not friends.");
        }

        friendshipService.deleteFriendship(accepted.get().getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Get relationship status (and friendship DTO if present) between authenticated user and profileId.
     * GET /friendship/status/{profileId}
     */
    @GetMapping("/status/{profileId}")
    public ResponseEntity<?> relationshipStatus(Principal principal, @PathVariable Long profileId) {
        User me = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        // Profile might be looked up via ProfileRepository (profileId is profile.id) or via userId.
        // This example assumes profileId is a user id (if you use profileId, adapt accordingly).
        // Try to find user with id = profileId
        Optional<User> maybeUser = userRepository.findById(profileId);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }
        User other = maybeUser.get();

        // Check accepted
        Optional<Friendship> accepted = friendshipService.findAcceptedBetween(me.getId(), other.getId());
        if (accepted.isPresent()) {
            return ResponseEntity.ok(toDTO(accepted.get(), me.getId()));
        }

        // Check pending in either direction
        Optional<Friendship> pending = friendshipService.findPendingBetween(me.getId(), other.getId());
        if (pending.isPresent()) {
            return ResponseEntity.ok(toDTO(pending.get(), me.getId()));
        }

        // no relation
        return ResponseEntity.ok().body("NONE");
    }

    /**
     * Helper: convert Friendship -> FriendshipResponseDTO with "other user" resolved.
     * actorId is the id of the currently authenticated user (so we can pick the 'other' user)
     */
    private FriendshipResponseDTO toDTO(Friendship f, Long actorId) {
        Long otherUserId = f.getRequester().getId().equals(actorId) ? f.getReceiver().getId() : f.getRequester().getId();
        String otherUsername = f.getRequester().getId().equals(actorId) ? f.getReceiver().getUsername() : f.getRequester().getUsername();
        return new FriendshipResponseDTO(f.getId(), otherUserId, otherUsername, f.getStatus().name(), f.getCreatedAt(), f.getUpdatedAt());
    }

    /**
     * Additionally: expose the player's accepted friends list for a given player id:
     * GET /friendship/player/{playerId}
     */
    @GetMapping("/player/{playerId}")
    public ResponseEntity<?> getAcceptedFriends(@PathVariable Long playerId) {
        try {
            List<com.mimicry.Friendship.FriendDTO> list = friendshipService.getAcceptedFriends(playerId);
            // Optionally transform FriendDTO -> FriendshipResponseDTO
            List<FriendshipResponseDTO> transformed = list.stream()
                    .map(fd -> new FriendshipResponseDTO(fd.getFriendshipId(), fd.getUserId(), fd.getUsername(), "ACCEPTED", null, null))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(transformed);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
