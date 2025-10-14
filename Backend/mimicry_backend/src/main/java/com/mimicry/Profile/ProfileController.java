package com.mimicry.Profile;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/profiles")
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private ProfileFriendshipService profileFriendshipService;

    /**
     * Retrieves a given profile and determines the profile object's unique characteristics
     *
     * @param playerId
     * @param viewerId
     * @return
     */
    @GetMapping("/player/{playerId}")
    public ResponseEntity<ProfileViewResponseDTO> getProfile(@PathVariable Long playerId, @RequestParam Long viewerId) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        User viewerUser = userRepository.findById(viewerId).orElse(null);
        if (playerUser == null || viewerUser == null)
            return ResponseEntity.badRequest().build();

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        Profile viewerProfile = profileRepository.findByPlayer(viewerUser).orElse(null);
        if (profile == null || viewerProfile == null)
            return ResponseEntity.badRequest().build();

        boolean isOwner = profile.getPlayer().getId().equals(viewerProfile.getPlayer().getId());
        boolean isFriend = profileFriendshipService.areFriends(viewerUser.getId(), playerUser.getId());

        // Map friends to the inner FriendDTO
        Set<ProfileViewResponseDTO.FriendDTO> friends = profile.getFriends().stream()
                .map(u -> new ProfileViewResponseDTO.FriendDTO(u.getId(), u.getUsername()))
                .collect(Collectors.toSet());

        // Build the response using the full constructor
        ProfileViewResponseDTO response = new ProfileViewResponseDTO(
                profile.getId(),
                profile.getPlayer().getUsername(),
                profile.getStatus(),
                profile.getLastActive(),
                profile.getJoinDate(),
                profile.getMembershipDurationInDays(),
                isOwner,
                isFriend,
                friends
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the respective user profile's friend list
     *
     * @param playerId
     * @return
     */
    @GetMapping("/player/{playerId}/friends")
    public ResponseEntity<Set<ProfileViewResponseDTO.FriendDTO>> getFriends(@PathVariable Long playerId) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        if (playerUser == null) {
            return ResponseEntity.badRequest().build();
        }

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().build();
        }

        Set<ProfileViewResponseDTO.FriendDTO> friends = profile.getFriends().stream()
                .map(u -> new ProfileViewResponseDTO.FriendDTO(u.getId(), u.getUsername()))
                .collect(Collectors.toSet());

        return ResponseEntity.ok(friends);
    }

    /**
     * Adds a friend to the user's list
     *
     * @param playerId
     * @return
     */
    @PostMapping("/player/{playerId}/add-friend/{friendId}")
    public ResponseEntity<Void> addFriend(@PathVariable Long playerId, @PathVariable Long friendId) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        User friendUser = userRepository.findById(friendId).orElse(null);
        if (playerUser == null || friendUser == null) {
            return ResponseEntity.badRequest().build();
        }

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().build();
        }

        if (profile.getFriends().contains(friendUser)) {
            return ResponseEntity.status(409).build();
        }

        profile.getFriends().add(friendUser);
        profileRepository.save(profile);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/player/{playerId}/remove-friend/{friendId}")
    public ResponseEntity<Void> removeFriend(@PathVariable Long playerId, @PathVariable Long friendId) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        User friendUser = userRepository.findById(friendId).orElse(null);
        if (playerUser == null || friendUser == null) {
            return ResponseEntity.badRequest().build();
        }

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().build();
        }

        if (!profile.getFriends().contains(friendUser)) {
            return ResponseEntity.status(404).build();
        }

        profile.getFriends().remove(friendUser);
        profileRepository.save(profile);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/player/{playerId}/activity-status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long playerId, @RequestParam String status) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        if (playerUser == null) {
            return ResponseEntity.badRequest().build(); // Invalid user ID
        }

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().build(); // Profile not found
        }

        if (!status.equalsIgnoreCase("ONLINE") && !status.equalsIgnoreCase("OFFLINE")) {
            return ResponseEntity.badRequest().build(); // Invalid status
        }

        profile.setStatus(status.toUpperCase());
        profile.setLastActive(LocalDateTime.now());

        profileRepository.save(profile);

        return ResponseEntity.ok().build();
    }

    @PatchMapping("/player/{playerId}")
    public ResponseEntity<ProfileViewResponseDTO> updateProfile(@PathVariable Long playerId, @RequestBody Profile updatedProfile) {
        User playerUser = userRepository.findById(playerId).orElse(null);
        if (playerUser == null) {
            return ResponseEntity.badRequest().build(); // Invalid user ID
        }

        Profile profile = profileRepository.findByPlayer(playerUser).orElse(null);
        if (profile == null) {
            return ResponseEntity.badRequest().build(); // Profile not found
        }

        if (updatedProfile.getPlayer() != null && updatedProfile.getPlayer().getUsername() != null) {
            profile.getPlayer().setUsername(updatedProfile.getPlayer().getUsername());
        }
        if (updatedProfile.getStatus() != null) {
            profile.setStatus(updatedProfile.getStatus());
        }
        if (updatedProfile.getJoinDate() != null) {
            profile.setJoinDate(updatedProfile.getJoinDate());
        }

        profileRepository.save(profile);

        ProfileViewResponseDTO response = new ProfileViewResponseDTO(profile,true, false);
        return ResponseEntity.ok(response);
    }

    // NOT YET IMPLEMENTED!
    @GetMapping("/player/search")
    public List<Profile> searchPlayer(@RequestParam String username) {
        // logic to retrieve a player requested via username
        // if it exists, validate; else, give "no such players" response
        // call getProfile() if validated and maps to another respective ID
    }
}
