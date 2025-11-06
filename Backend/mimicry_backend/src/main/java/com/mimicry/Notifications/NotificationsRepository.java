package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    Optional<Notifications> findById(Long id);
    void deleteById(Long id);

    List<Notifications> findByToUsernameAndReadFalse(String username);
    List<Notifications> findByTypeAndReadFalse(NotificationsType type);

    List<Notifications> findByUserNotificationsAndTypeNotAndReadFalse(UserNotifications container, NotificationsType notificationsType);
}

