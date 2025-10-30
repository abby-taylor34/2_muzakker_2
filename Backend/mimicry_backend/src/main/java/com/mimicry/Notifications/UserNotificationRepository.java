package com.mimicry.Notifications;


import com.mimicry.Profile.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
    UserNotifications findByProfileUsername(String username);
}

