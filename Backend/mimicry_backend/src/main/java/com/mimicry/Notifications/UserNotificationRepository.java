package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025
 *
 * Create the UserNotifications table within the DB and create the helper function for it.
 */
public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
    /*
    findByProfile_Player_Username finds the UserNotifications for the User which is found by their username
     */
    UserNotifications findByProfile_Player_Username(String username);
}

