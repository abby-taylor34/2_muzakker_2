package com.mimicry.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Abby Taylor
 * @Date: 11/06/2025
 *
 * NotificationsRepository contains the link between the notifications_websocket DB and the formatting code.
 * This interface contains various helper functions to make sure we can populate, delete, and find the certain
 * Notifications objects we need within the WebSocket implementation.
 */
public interface NotificationsRepository extends JpaRepository<Notifications, Long> {
    /*
    Find the list of Notifications by id. It is optional since if none is found, it will return null or
    populate the JSON in which the id has for a Notifications object.
     */
    Optional<Notifications> findById(Long id);
    /*
    Delete a specific Notifications object via their specific and unique id. This is used in clearing a
    singular Notifications object from a users personal notifications list.
     */
    void deleteById(Long id);
    /*
    Finds certain Notifications in a list format by their type and if they are unread. Essentially, we use this
    for broadcasts specifically and finding the unread ones for a certain user within PastNotifications.
     */
    List<Notifications> findByTypeAndReadFalse(NotificationsType type);
    /*
    Find the user's UserNotifications list and by which ones AREN'T the specified type (we use Broadcast as the type,
    so finding all private Notifications) and if they are unread.
     */
    List<Notifications> findByUserNotificationsAndTypeNotAndReadFalse(UserNotifications container, NotificationsType notificationsType);

    List<Notifications> findByUserNotifications(UserNotifications container);

    List<Notifications> findByUserNotificationsAndTypeAndReadFalse(UserNotifications container, NotificationsType notificationsType);
}

