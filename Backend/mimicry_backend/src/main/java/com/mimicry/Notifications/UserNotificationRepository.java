package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version finished)
 *
 * Create the UserNotifications table within the DB and create the helper function for it.
 */
public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
    /*
    findByProfile_Player_Username finds the UserNotifications for the User which is found by their username
     */
    UserNotifications findByProfile_Player_Username(String username);
}

