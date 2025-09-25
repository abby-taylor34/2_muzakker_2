package org.springframework.samples.petclinic.system;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Styled Welcome Controller for the Mimicry Health Repository
 */

// AUTHOR OF MODIFIED CODE: ANNA HLUSAK
@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return """
                <html>
                <head>
                    <title>Mimicry Health Repository</title>
                </head>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; padding: 20px; background-color: #f0f8ff;">
                    <h1 style="color: darkred; text-shadow: 1px 1px 2px #aaa;">Welcome to the Mimicry Health Repository!</h1>
                    <p style="font-size: 18px; color: #2E4053;">
                        This system simulates player health (HP) for Anna Hlusak's Mimicry experiments. You can create dummy players, 
                        deal damage, heal, and reset HP using the endpoints below.
                    </p>
                    
                    <h2 style="color: green; text-decoration: underline;">Available Endpoints & How to Use</h2>
                    <ol>
                        <li>
                            <b>Create dummy players</b>: <span style="color: #2980B9;">GET /health/create</span>
                            <br>Creates 4 players with starting HP (Anna, Cole, Abby, Corbin)
                        </li>
                        <li>
                            <b>View all player HP</b>: <span style="color: #27AE60;">GET /health</span>
                            <br>Returns a JSON array of all players and their current HP
                        </li>
                        <li>
                            <b>View a specific player's HP</b>: <span style="color: #2980B9;">GET /health/{id}</span>
                            <br>Replace <i>{id}</i> with the player's numeric ID
                        </li>
                        <li>
                            <b>Damage a player</b>: <span style="color: #E74C3C;">PUT /health/{id}/damage/{amount}</span>
                            <br>Example: /health/1/damage/20 will subtract 20 HP from player 1
                        </li>
                        <li>
                            <b>Heal a player</b>: <span style="color: #27AE60;">PUT /health/{id}/heal/{amount}</span>
                            <br>Example: /health/2/heal/15 will add 15 HP to player 2
                        </li>
                        <li>
                            <b>Reset a player's HP</b>: <span style="color: #8E44AD;">PUT /health/{id}/reset</span>
                            <br>Example: /health/3/reset restores player 3's HP to 100
                        </li>
                    </ol>
                </body>
                </html>
                """;
    }
}
