package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Interactive Welcome Controller to introduce the PlayerController API
 * and provide instructions for usage.
 *
 * AUTHOR: Anna Hlusak (Modified Edition)
 */

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return """
                <html>
                <head>
                    <title>Player Controller API</title>
                </head>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; padding: 20px;">
                    <h1 style="color: #2E86C1;">Welcome to the Player Controller API!</h1>
                    
                    <p>This API was developed by Anna Hlusak for 2_Muzzaker_2's Mimicry and allows you to manage a repository of players, each with:</p>
                    <ul>
                        <li><b>Username</b></li>
                        <li><b>Role</b> (e.g., <span style="color: #27AE60;">Seeker</span>, <span style="color: #E67E22;">Guardian</span>)</li>
                        <li><b>Level</b> (numeric)</li>
                        <li><b>Activity Status</b></li>
                    </ul>
                    
                    <h2 style="color: #C0392B;">Available Endpoints:</h2>
                    <ol>
                        <li>
                            <b>List all players</b>: <span style="color: #2980B9;">GET /players</span>
                            <br>Returns a JSON array of all players.
                        </li>
                        <li>
                            <b>Create a new player</b>: <span style="color: #27AE60;">POST /players</span>
                            <br>Body example: <code>{ "username": "Anna", "role": "Seeker", "level": 1, "active": true }</code>
                        </li>
                        <li>
                            <b>Get a player by username</b>: <span style="color: #2980B9;">GET /players/{username}</span>
                            <br>Example: /players/Anna
                        </li>
                        <li>
                            <b>Update a player</b>: <span style="color: #F39C12;">PUT /players/{username}</span>
                            <br>Body example: JSON with updated player info
                        </li>
                        <li>
                            <b>Delete a player</b>: <span style="color: #E74C3C;">DELETE /players/{username}</span>
                        </li>
                        <li>
                            <b>Search players by role</b>: <span style="color: #8E44AD;">GET /players/role/{role}</span>
                            <br>Example: /players/role/Seeker
                        </li>
                        <li>
                            <b>Level up a player</b>: <span style="color: #27AE60;">PUT /players/{username}/level-up</span>
                            <br>Example: /players/Anna/level-up
                        </li>
                        <li>
                            <b>Search players by name or role</b>: <span style="color: #2980B9;">GET /players/search?name={name}</span>
                            <br>Example: /players/search?name=Anna
                        </li>
                    </ol>

                </body>
                </html>
                """;
    }
}


