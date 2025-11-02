package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025 (version 1 finished)
 *
 * The NotificationsRepository makes a connection between the SQL DB in the form of a
 * table of Notifications objects.
 *
 * There are various helper functions below that are explained in the code.
 */
public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    /*
    The findById function finds all Notifications objects by the Notifications Id inputted
     */
    Optional<Notifications> findById(Long id);
    /*
    The deleteById function deletes a single Notifications object from the table using the
    Notifications Id field.
     */
    void deleteById(Long id);
    /*
    findByToUsernameAndTypeAndReadFalse finds all Notifications objects relating to the username inputted
    and the correct type inputted as well. This is specifically used for ADMIN_BROADCAST types within
    the NotificationsServer.
     */
    List<Notifications> findByToUsernameAndTypeAndReadFalse(String username, NotificationsType type);

    List<Notifications> findByToUsernameAndTypeNotAndReadFalse(String username, NotificationsType notificationsType);

    List<Notifications> findByToUsernameAndReadFalse(String username);

    long countByToUsernameAndReadFalse(String username);

    @Query("UPDATE Notifications n SET n.read = true WHERE n.toUsername = :username AND n.read = false")
    void updateRead(@Param("username") String username);
}

