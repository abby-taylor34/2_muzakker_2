package com.mimicry.Profile;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProfileFriendshipService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    public boolean areFriends(Long viewerUserId, Long targetUserId) {
        User viewerUser = userRepository.findById(viewerUserId).orElse(null);
        User targetUser = userRepository.findById(targetUserId).orElse(null);

        if (viewerUser == null || targetUser == null) return false;

        Profile viewerProfile = profileRepository.findByPlayer(viewerUser).orElse(null);
        Profile targetProfile = profileRepository.findByPlayer(targetUser).orElse(null);

        if (viewerProfile == null || targetProfile == null) return false;

        return viewerProfile.getFriends().contains(targetUser);
    }
}
