package com.example.demo.websocket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    List<Notifications> findByToUsername(String username);
    Optional<Notifications> findById(Long id);
    void deleteById(Long id);

    List<Notifications> findByToUsernameAndSentFalse(String username);
    List<Notifications> findByTypeAndSentFalse(NotificationType type);

    List<Notifications> findByType(NotificationType notificationType);
}
