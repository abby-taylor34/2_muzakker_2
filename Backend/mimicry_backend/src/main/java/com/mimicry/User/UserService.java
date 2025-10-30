package com.mimicry.User;

import com.mimicry.Notifications.UserNotificationRepository;
import com.mimicry.Notifications.UserNotifications;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    @Autowired
    private UserNotificationRepository userNotificationRepository;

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
        profile.setLastActive(new Date());
        profile.setJoinDate(new Date());
        profile.setTotalKills(0);
        profile.setTotalGamesWon(0);

        profileRepository.save(profile);
        UserNotifications notifications = new UserNotifications(profile);
        userNotificationRepository.save(notifications);

        return savedUser;
    }
}
