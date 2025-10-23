package com.mimicry.Profile;

import com.mimicry.Friendship.FriendDTO;
import com.mimicry.Friendship.FriendshipService;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/profiles")
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private FriendshipService friendshipService;

    /**
     * Retrieve profile and whether viewer is friend/owner
     */
    @GetMapping("/player/{playerId}")
    public ResponseEntity<?> getProfile(@PathVariable Long playerId, @RequestParam Long viewerId) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        User viewerUser = userRepository.findById(viewerId).orElse(null);
        if (playerUser == null || viewerUser == null) return ResponseEntity.badRequest().build();

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) return ResponseEntity.badRequest().build();

        boolean isOwner = playerId.equals(viewerId);
        boolean isFriend = friendshipService.findAcceptedBetween(playerId, viewerId).isPresent();

        ProfileViewResponseDTO profileDTO = new ProfileViewResponseDTO(profile, isOwner, isFriend);
        List<FriendDTO> friends = friendshipService.getAcceptedFriends(playerId);

        // Optional: wrap in one DTO if you want profile + friends in one response
        return ResponseEntity.ok(new ProfileWithFriendsDTO(profileDTO, friends));
    }

    /**
     * Get just the friend list for a profile
     */
    @GetMapping("/player/{playerId}/friends")
    public ResponseEntity<List<FriendDTO>> getFriends(@PathVariable Long playerId) {
        try {
            List<FriendDTO> friends = friendshipService.getAcceptedFriends(playerId);
            return ResponseEntity.ok(friends);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * Send a friend request
     */
    @PostMapping("/player/{playerId}/friend-request/{targetId}")
    public ResponseEntity<?> sendFriendRequest(@PathVariable Long playerId, @PathVariable Long targetId) {
        try {
            friendshipService.sendRequest(playerId, targetId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Accept a friend request
     */
    @PostMapping("/friendship/{friendshipId}/accept")
    public ResponseEntity<?> acceptFriend(@PathVariable Long friendshipId, @RequestParam Long receiverId) {
        try {
            friendshipService.acceptRequest(friendshipId, receiverId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Reject a friend request
     */
    @DeleteMapping("/friendship/{friendshipId}/reject")
    public ResponseEntity<?> rejectFriend(@PathVariable Long friendshipId, @RequestParam Long receiverId) {
        try {
            friendshipService.rejectRequest(friendshipId, receiverId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Update profile status
     */
    @PutMapping("/player/{playerId}/activity-status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long playerId, @RequestParam String status) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        if (playerUser == null) return ResponseEntity.badRequest().build();

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) return ResponseEntity.badRequest().build();

        if (!status.equalsIgnoreCase("ONLINE") && !status.equalsIgnoreCase("OFFLINE")) {
            return ResponseEntity.badRequest().build();
        }

        profile.setStatus(status.toUpperCase());
        profile.setLastActive(LocalDateTime.now());
        profileRepository.save(profile);

        return ResponseEntity.ok().build();
    }
}
