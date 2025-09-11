package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDateTime;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Welcome to Mimicry! Prepare for your adventure.";
    }
    
    @GetMapping("/{name}")
    public String welcomePlayer(@PathVariable String name) {
        return "Welcome to Mimicry, " + name + "! Let the games begin.";
    }

    @GetMapping("/{name}/time")
    public String welcomePlayerWithTime(@PathVariable String playerName) {
        return "Hello " + playerName + "! The current in-game time is: " + LocalDateTime.now();
    }
}
