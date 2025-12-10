package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * UserNotificationRepository connects the UserNotifications table to the DB involved. We have one helper
 * function within the interface.
 */
public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
    /*
    Finding the profile via the inputted username.
    Structure is as follows: Profile -> Player (User) -> Username
     */
    UserNotifications findByProfile_Player_Username(String username);

    void deleteByProfile_Id(Long id);

    @Query("SELECT un FROM UserNotifications un " +
            "JOIN FETCH un.profile p " +
            "JOIN FETCH p.player")
    List<UserNotifications> findAllWithProfileAndPlayer();
}

