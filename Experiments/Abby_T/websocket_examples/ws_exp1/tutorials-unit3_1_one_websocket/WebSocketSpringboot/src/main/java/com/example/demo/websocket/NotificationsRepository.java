package com.example.demo.websocket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    Optional<Notifications> findById(Long id);
    void deleteById(Long id);

    List<Notifications> findByToUsernameAndSentFalse(String username);
    List<Notifications> findByTypeAndSentFalse(NotificationType type);


}
