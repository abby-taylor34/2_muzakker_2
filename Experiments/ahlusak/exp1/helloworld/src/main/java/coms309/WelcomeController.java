package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDateTime;

// AUTHOR OF MODIFIED CODE: ANNA HLUSAK
@RestController
class WelcomeController {

    // Helper method to get a random fortune
    private String getRandomFortune() {
        String[] fortunes = {
                "You will discover plentiful treasure...",
                "Beware of the saber tooth!",
                "Try out new character power-ups!",
                "A mysterious ally will appear...",
                "Adventure is just around the corner..."
        };
        int idx = (int) (Math.random() * fortunes.length);
        return fortunes[idx];
    }

    // Root endpoint with random fortune
    @GetMapping("/")
    public String welcome() {
        return String.format("""
                <html>
                <head>
                    <title>Mimicry Welcome</title>
                </head>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; padding: 20px; background-color: #f0f8ff;">
                    <h1 style="color: purple; text-shadow: 1px 1px 2px #aaa;">Welcome to Mimicry!</h1>
                    <p>The current in-game time is: <b style="color: darkred;">%s</b></p>
                    <p style="font-size:18px; color: darkblue;">Prepare for your adventure...</p>
                    <h2 style="color: green; text-decoration: underline;">Your fortune:</h2>
                    <p style="font-size:16px; color: #2E8B57; font-style: italic;">%s</p>
                    <hr style="border: 1px dashed #888;">
                    <p style="text-align:center; font-size:16px; color: #555;"><i><b>Good luck in the round ahead!</b></i></p>
                </body>
                </html>
                """, LocalDateTime.now(), getRandomFortune());
    }

    // Player welcome message with fortune - not yet implemented, need to connect to exp2 (for demo 2)
    @GetMapping("/{playerName}")
    public String welcomePlayer(@PathVariable String playerName) {
        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px; background-color: #fff8dc;">
                    <h1 style="color: #8B008B;">Welcome to Mimicry, %s!</h1>
                    <p style="font-size:16px; color: #555;">Let the games begin.</p>
                    <h2 style="color: green; text-decoration: underline;">Your fortune:</h2>
                    <p style="color: #228B22; font-style: italic;">%s</p>
                </body>
                </html>
                """, playerName, getRandomFortune());
    }

    // Player welcome with current time + fortune - not yet implemented, need to connect to exp2 (for demo 2)
    @GetMapping("/{playerName}/time")
    public String welcomePlayerWithTime(@PathVariable String playerName) {
        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px; background-color: #e6f7ff;">
                    <h1 style="color: #1E90FF;">Hello %s!</h1>
                    <p>The current in-game time is: <b style="color: darkred;">%s</b></p>
                    <h2 style="color: blue; text-decoration: underline;">Your fortune:</h2>
                    <p style="color: #00008B; font-style: italic;">%s</p>
                </body>
                </html>
                """, playerName, LocalDateTime.now(), getRandomFortune());
    }

    // ADDITIONAL FOR LATER DEVELOPMENT

    // Styled HTML response
    @GetMapping("/styled")
    public String styledMessage() {
        return """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px; background-color: #fffaf0;">
                    <h1 style="color: purple; text-shadow: 1px 1px 2px #aaa;">Welcome to Mimicry!</h1>
                    <p style="font-size:18px; color: darkblue;">Adventure awaits...</p>
                    <p style="font-style:italic; color: gray;">Try your luck with /fortune</p>
                </body>
                </html>
                """;
    }

    // Fortune endpoint
    @GetMapping("/fortune")
    public String fortune() {
        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px; background-color: #f5f5f5;">
                    <h2 style="color: green; text-decoration: underline;">Your fortune:</h2>
                    <p style="color: green; font-size:16px; font-style: italic;">%s</p>
                </body>
                </html>
                """, getRandomFortune());
    }
}
;