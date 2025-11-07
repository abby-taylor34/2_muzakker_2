package com.mimicry.Profile;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.UserStats.UserStats;
import com.mimicry.UserStats.UserStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Author: Anna Hlusak
 *
 * Service class responsible for managing {@link Profile} entities.
 * This service provides methods to:
 *     Create or retrieve a profile for a user
 *     Synchronize profile statistics with {@link UserStats}
 *     Update profile status (ONLINE/OFFLINE)
 *     Update profile activity timestamps
 * All operations arr transactional to ensure database consistency.
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final UserStatsRepository userStatsRepository;

    /**
     * Retrieves an existing profile for the given user ID, or creates a new one
     * if none exists.
     *
     * @param userId the ID of the user
     * @return the existing or newly created {@link Profile}
     * @throws RuntimeException if the user with the given ID does not exist
     */
    @Transactional
    public Profile getOrCreateProfile(Long userId) {
        Optional<Profile> existingProfile = profileRepository.findByPlayer_Id(userId);
        if (existingProfile.isPresent()) {
            return existingProfile.get();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Profile profile = new Profile(user, "ACTIVE", java.sql.Timestamp.valueOf(LocalDateTime.now()),
                java.sql.Date.valueOf(LocalDate.now()));
        return profileRepository.save(profile);
    }

    /**
     * Synchronizes the {@link Profile} statistics with the corresponding {@link UserStats}.
     * Updates total kills, total games won, and last active timestamp.
     *
     * @param userId the ID of the user whose profile should be synchronized
     */
    @Transactional
    public void syncProfileWithUserStats(Long userId) {
        Profile profile = getOrCreateProfile(userId);
        Optional<UserStats> userStatsOpt = userStatsRepository.findByUserId(userId);

        if (userStatsOpt.isPresent()) {
            UserStats userStats = userStatsOpt.get();
            profile.updateFromUserStats(userStats);
            profileRepository.save(profile);
        }
    }

    /**
     * Updates the status of a user's profile.
     *
     * @param userId the ID of the user
     * @param status the new status (e.g., "ONLINE" or "OFFLINE")
     */
    @Transactional
    public void updateProfileStatus(Long userId, String status) {
        Profile profile = getOrCreateProfile(userId);
        profile.setStatus(status);
        profile.setLastActive(Timestamp.valueOf(LocalDateTime.now()));
        profileRepository.save(profile);
    }

    /**
     * Updates the last activity timestamp of a user's profile to now and
     * sets the status to "ONLINE".
     *
     * @param userId the ID of the user
     */
    @Transactional
    public void updateProfileActivity(Long userId) {
        Profile profile = getOrCreateProfile(userId);
        profile.setLastActive(Timestamp.valueOf(LocalDateTime.now()));
        profile.setStatus("ONLINE");
        profileRepository.save(profile);
    }
}