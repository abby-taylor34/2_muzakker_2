package com.mimicry.Friendship;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.Profile.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for handling friend requests and relationships.
 * Now uses manual requesterId / receiverId in all endpoints.
 */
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
     * Send a friend request from requesterId to receiverId.
     * POST /friendship/{requesterId}/request/{receiverId}
     */
    @PostMapping("/{requesterId}/request/{receiverId}")
    public ResponseEntity<?> sendRequest(@PathVariable Long requesterId, @PathVariable Long receiverId) {
        try {
            Friendship created = friendshipService.sendRequest(requesterId, receiverId);
            return ResponseEntity.ok(toDTO(created, requesterId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    /**
     * Accept a pending friend request.
     * POST /friendship/{requesterId}/accept/{receiverId}
     */
    @PostMapping("/{requesterId}/accept/{receiverId}")
    public ResponseEntity<?> acceptRequest(@PathVariable Long requesterId, @PathVariable Long receiverId) {
        Optional<Friendship> pending = friendshipService.findPendingBetween(requesterId, receiverId);
        if (pending.isEmpty()) {
            return ResponseEntity.badRequest().body("No pending request from that user.");
        }
        Friendship accepted = friendshipService.acceptRequest(pending.get().getId(), receiverId);
        return ResponseEntity.ok(toDTO(accepted, receiverId));
    }

    /**
     * Reject a pending friend request.
     * POST /friendship/{requesterId}/reject/{receiverId}
     */
    @PostMapping("/{requesterId}/reject/{receiverId}")
    public ResponseEntity<?> rejectRequest(@PathVariable Long requesterId, @PathVariable Long receiverId) {
        Optional<Friendship> pending = friendshipService.findPendingBetween(requesterId, receiverId);
        if (pending.isEmpty()) {
            return ResponseEntity.badRequest().body("No pending request from that user.");
        }
        friendshipService.rejectRequest(pending.get().getId(), receiverId);
        return ResponseEntity.ok().build();
    }

    /**
     * Unfriend an existing friendship.
     * DELETE /friendship/{user1Id}/unfriend/{user2Id}
     */
    @DeleteMapping("/{user1Id}/unfriend/{user2Id}")
    public ResponseEntity<?> unfriend(@PathVariable Long user1Id, @PathVariable Long user2Id) {
        Optional<Friendship> accepted = friendshipService.findAcceptedBetween(user1Id, user2Id);
        if (accepted.isEmpty()) {
            return ResponseEntity.badRequest().body("You are not friends.");
        }
        friendshipService.deleteFriendship(accepted.get().getId());
        return ResponseEntity.ok().build();
    }

    /**
     * Check relationship status between two users.
     * GET /friendship/{user1Id}/status/{user2Id}
     */
    @GetMapping("/{user1Id}/status/{user2Id}")
    public ResponseEntity<?> relationshipStatus(@PathVariable Long user1Id, @PathVariable Long user2Id) {
        Optional<Friendship> accepted = friendshipService.findAcceptedBetween(user1Id, user2Id);
        if (accepted.isPresent()) return ResponseEntity.ok(toDTO(accepted.get(), user1Id));

        Optional<Friendship> pending = friendshipService.findPendingBetween(user1Id, user2Id);
        if (pending.isPresent()) return ResponseEntity.ok(toDTO(pending.get(), user1Id));

        return ResponseEntity.ok("NONE");
    }

    /**
     * Get all accepted friends for a given user.
     * GET /friendship/player/{userId}
     */
    @GetMapping("/player/{userId}")
    public ResponseEntity<?> getAcceptedFriends(@PathVariable Long userId) {
        try {
            List<FriendDTO> list = friendshipService.getAcceptedFriends(userId);
            List<FriendshipResponseDTO> transformed = list.stream()
                    .map(fd -> new FriendshipResponseDTO(fd.getFriendshipId(), fd.getUserId(),
                            fd.getUsername(), "ACCEPTED", null, null))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(transformed);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Helper: convert Friendship -> FriendshipResponseDTO.
     * @param f Friendship entity
     * @param actorId the "current actor" id for determining the other user
     */
    private FriendshipResponseDTO toDTO(Friendship f, Long actorId) {
        Long otherUserId = f.getRequester().getId().equals(actorId) ? f.getReceiver().getId() : f.getRequester().getId();
        String otherUsername = f.getRequester().getId().equals(actorId) ? f.getReceiver().getUsername() : f.getRequester().getUsername();
        return new FriendshipResponseDTO(f.getId(), otherUserId, otherUsername, f.getStatus().name(), f.getCreatedAt(), f.getUpdatedAt());
    }
}
