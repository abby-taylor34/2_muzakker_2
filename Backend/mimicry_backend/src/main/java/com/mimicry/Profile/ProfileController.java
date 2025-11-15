package com.mimicry.Profile;

import com.mimicry.Friendship.FriendDTO;
import com.mimicry.Friendship.FriendshipService;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * Author: Anna Hlusak
 *
 * Controller functions belonging to the profile table.
 */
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
        profile.setLastActive(new Date());
        profileRepository.save(profile);

        return ResponseEntity.ok().build();
    }

    /**
     * Update profile picture
     */
    @PutMapping("/player/{playerId}/profile-pic")
    public ResponseEntity<Void> updateProfilePic(@PathVariable Long playerId, @RequestParam String profilePicture) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        if (playerUser == null) return ResponseEntity.badRequest().build();

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) return ResponseEntity.badRequest().build();

        profile.setProfilePicture(profilePicture);
        profileRepository.save(profile);

        return ResponseEntity.ok().build();

    }
}

