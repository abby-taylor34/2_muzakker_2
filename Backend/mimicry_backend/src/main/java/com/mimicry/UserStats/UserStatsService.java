package com.mimicry.UserStats;

import com.mimicry.Profile.ProfileService;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Author: Anna Hlusak
 *
 * Service class for managing {@link UserStats}.
 *
 * Provides methods for retrieving, creating, and updating user statistics,
 * including adding coins and experience, processing purchases, and updating
 * stats after games. Automatically synchronizes changes with the user's profile
 * using {@link ProfileService}.
 *
 * All operations are transactional to ensure consistency of statistics updates.
 *
 * FOR CORBYN - SOME OF THE TRANSACTIONAL FUNCTIONS FOR THE COSMETICS SHOP CAN BE FOUND HERE!
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserStatsService {

    private final UserStatsRepository userStatsRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService; // Add this

    /**
     * Retrieves the {@link UserStats} for a given user ID. If no stats exist, a new
     * {@link UserStats} object is created and persisted.
     *
     * @param userId The ID of the user.
     * @return The existing or newly created {@link UserStats}.
     * @throws RuntimeException if the user with the given ID does not exist.
     */
    @Transactional
    public UserStats getOrCreateUserStats(Long userId) {
        Optional<UserStats> existingStats = userStatsRepository.findByUserId(userId);
        if (existingStats.isPresent()) {
            return existingStats.get();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        UserStats userStats = new UserStats(user);
        return userStatsRepository.save(userStats);
    }

    /**
     * Updates the {@link UserStats} for a user after a completed game.
     * Applies the game result, saves the updated stats, and synchronizes
     * the profile with the latest statistics.
     *
     * @param userId The ID of the user.
     * @param gameResult The result of the completed game.
     * @return The updated {@link UserStats} after applying the game result.
     */
    @Transactional
    public UserStats updateStatsAfterGame(Long userId, GameResult gameResult) {
        UserStats userStats = getOrCreateUserStats(userId);
        userStats.updateStatsAfterGame(gameResult);
        UserStats savedStats = userStatsRepository.save(userStats);

        // Sync with profile after game
        profileService.syncProfileWithUserStats(userId);

        return savedStats;
    }

    /**
     * Adds coins to a user's {@link UserStats}.
     * Updates the database and synchronizes the user's profile.
     *
     * @param userId The ID of the user.
     * @param coins Number of coins to add.
     */
    @Transactional
    public void addCoins(Long userId, int coins) {
        UserStats userStats = getOrCreateUserStats(userId);
        userStats.addCoins(coins);
        userStatsRepository.save(userStats);

        // Sync with profile
        profileService.syncProfileWithUserStats(userId);

        log.info("Added {} coins to user {}", coins, userId);
    }

    /**
     * Adds experience points to a user's {@link UserStats}.
     * Updates the database and synchronizes the user's profile.
     *
     * @param userId The ID of the user.
     * @param experience Number of experience points to add.
     */
    @Transactional
    public void addExperience(Long userId, int experience) {
        UserStats userStats = getOrCreateUserStats(userId);
        userStats.addExperience(experience);
        userStatsRepository.save(userStats);

        // Sync with profile
        profileService.syncProfileWithUserStats(userId);

        log.info("Added {} experience to user {}", experience, userId);
    }

    /**
     * Processes a purchase for a user, deducting coins if affordable.
     * Updates the database and synchronizes the user's profile.
     *
     * @param userId The ID of the user.
     * @param cost The cost of the item in coins.
     * @return True if the purchase was successful, false otherwise.
     */
    @Transactional
    public boolean purchaseItem(Long userId, int cost) {
        UserStats userStats = getOrCreateUserStats(userId);
        boolean success = userStats.purchase(cost);
        if (success) {
            userStatsRepository.save(userStats);

            // Sync with profile
            profileService.syncProfileWithUserStats(userId);

            log.info("User {} purchased item for {} coins", userId, cost);
        } else {
            log.warn("User {} cannot afford item costing {} coins (has: {})",
                    userId, cost, userStats.getCurrentCoins());
        }
        return success;
    }
}