package com.mimicry.Profile;

import com.mimicry.User.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

public class ProfileController {

    @GetMapping("/player/{playerId}")
    public Profile getProfile(@PathVariable Long playerId) {
        // logic to retrieve the profile of the respective user
    }

    @GetMapping("/player/{playerId}/friends")
    public Set<User> getFriends(@PathVariable Long playerId) {
        // logic to retrieve the respective user profile's friend list
    }

    @GetMapping("/player/{playerId}/stats")
    public ProfileStatsDTO getStats(@PathVariable Long playerId) {
        // logic to retrieve the respective user's stats including
        // monster kills, games won, membership duration and activity status
    }

    @GetMapping("/player/search")
    public List<Profile> searchPlayer(@RequestParam String username) {
        // logic to retrieve a player requested via username
        // if it exists, validate; else, give "no such players" response
        // call getProfile() if validated and maps to another respective ID
    }

    @PutMapping("/player/{playerId}/activitystatus")
    public ResponseEntity<Void> updateStatus(@PathVariable Long playerId, @RequestParam String status) {
        // logic to update dynamic stats including status (online/offline) and last active
    }

    @PatchMapping("/player/{playerId}")
    public Profile updateProfile(@PathVariable Long playerId, @RequestBody Profile updatedProfile) {
        // logic to update profile of any manual modifications (username, bio - if
        // we decide to implement that), and pfp
    }

    @PostMapping("/player/{playerId}/add-friend/{friendId}")
    public ResponseEntity<Void> addFriend(@PathVariable Long playerId, @PathVariable Long friendId) {
        // logic to add friend
    }

    @DeleteMapping("/player/{playerId}/remove-friend/{friendId}")
    public ResponseEntity<Void> removeFriend(@PathVariable Long playerId, @PathVariable Long friendId) {
        // logic to remove friend
    }
}
