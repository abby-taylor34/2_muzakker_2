package com.mimicry.Notifications;


import org.springframework.data.jpa.repository.JpaRepository;


public interface UserNotificationRepository extends JpaRepository<UserNotifications, Long> {
}

