package com.mimicry.Notifications;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestNotificationController {

    private final NotificationsService notificationsService;

    @GetMapping("/send-test")
    public String sendTest(@RequestParam String username, @RequestParam String message) {
        notificationsService.processDirectNotificationString(username, message);
        return "Sent to " + username;
    }
}
