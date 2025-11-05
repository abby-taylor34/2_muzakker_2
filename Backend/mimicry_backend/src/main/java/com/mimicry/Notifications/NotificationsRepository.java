package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version finished)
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
    /*
    findByToUsernameAndTypeNotAndReadFalse finds all Notifications objects relating to the username inputted
    and the NotificationsType that ISN'T declared in the function. This is specifically used to find
    any unread PRIVATE messages, so the type not is ADMIN_BROADCAST.
     */
    List<Notifications> findByToUsernameAndTypeNotAndReadFalse(String username, NotificationsType notificationsType);
}

