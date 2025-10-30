package com.mimicry.Notifications;


import com.mimicry.Profile.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
    UserNotifications findByProfile_Player_Username(String username);

}

