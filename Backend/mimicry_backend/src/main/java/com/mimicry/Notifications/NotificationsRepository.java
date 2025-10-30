package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    Optional<Notifications> findById(Long id);
    void deleteById(Long id);

    @Query("SELECT n FROM Notifications n " +
            "JOIN n.userNotifications un " +
            "JOIN un.profile p " +
            "JOIN p.player u " +
            "WHERE u.username = :username AND n.read = false AND n.type != 'ADMIN_BROADCAST'")
    List<Notifications> findUnreadByUsername(@Param("username") String username);
    List<Notifications> findByUserNotificationsAndReadFalse(UserNotifications userNotifications);
    List<Notifications> findByTypeAndReadFalse(NotificationsType type);

    List<Notifications> findByToUsernameAndTypeAndReadFalse(String username, NotificationsType type);
}

