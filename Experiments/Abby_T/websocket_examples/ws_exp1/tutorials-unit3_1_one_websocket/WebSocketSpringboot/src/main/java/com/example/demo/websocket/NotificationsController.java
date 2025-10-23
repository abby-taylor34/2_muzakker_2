package com.example.demo.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/notification")
public class NotificationsController {
    @Autowired
    private NotificationsRepository notificationsRepository;

    //POST a notification to someone
    @PostMapping
    public Notifications sendNotification(@RequestParam String fromUsername, @RequestParam String toUsername, @RequestBody String message) {
        LocalDateTime now = LocalDateTime.now();
        Notifications newNotif = new Notifications(message, fromUsername, toUsername, now);
        notificationsRepository.save(newNotif);

        NotificationsWebsocket.sendNotification(fromUsername, toUsername, message);
        return newNotif;
    }

    //GET notifications list
    @GetMapping("/{username}")
    public List<Notifications> findAllNotifications(@PathVariable String username) {
        return notificationsRepository.findByToUsername(username);
    }

    //GET preferred notifications list
    @GetMapping("/{username}/tagged")
    public List<Notifications> findAllTaggedNotifications(@PathVariable String username) {
        List<Notifications> taggedNotifications = new ArrayList<>();
        List<Notifications> notifications = notificationsRepository.findByToUsername(username);
        for (Notifications notification : notifications) {
            if (notification.isTaggedNotification()){
                taggedNotifications.add(notification);
            }
        }
        return taggedNotifications;
    }

    //PUT preferred notification
    @PutMapping("{id}/tag/{username}")
    public Notifications tagNotification(@PathVariable Long id, @PathVariable String username) {
        Notifications notif = notificationsRepository.findById(id).orElse(null);
        if (notif != null) {
            notif.setTaggedNotification(true);
            notificationsRepository.save(notif);
        }
        return notif;
    }

    //DELETE notifications
    /**
     * This can be seen as deleting all of the user's notifications, besides preferred
     */
    @DeleteMapping("/delete/{username}")
    public void deleteNotifications(@PathVariable String username) {
        for (Notifications notification : notificationsRepository.findByToUsername(username)) {
            if (!notification.isTaggedNotification()) {
                notificationsRepository.delete(notification);
            }
        }
    }

    /**
     * This can also be done by deleting a specific one, such as a x button on the notification
     */
    @DeleteMapping("/delete/{id}")
    public void deleteNotification(@PathVariable Long id) {
        notificationsRepository.deleteById(id);
    }
}
