package com.mimicry.User;

import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Service class responsible for managing {@link User} entities and their
 * associated {@link Profile} records.
 *
 * This service provides methods to:
 *     Create a new user
 *     Automatically generate a default profile for the user upon creation
 *
 * This COULD be consolidated looking forwards - it was simply made to test the websocket more easily without manipulating code already functional
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    public UserService(UserRepository userRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public User createUser(User user) {
        // Save the user
        User savedUser = userRepository.save(user);

        // Create default profile for the user
        Profile profile = new Profile();
        profile.setPlayer(savedUser);
        profile.setStatus("OFFLINE");
        profile.setLastActive(LocalDateTime.now());
        profile.setJoinDate(LocalDate.now());
        profile.setTotalKills(0);
        profile.setTotalGamesWon(0);

        profileRepository.save(profile);

        return savedUser;
    }
}
