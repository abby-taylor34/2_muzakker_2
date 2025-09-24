package coms309.player;

import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

// AUTHOR OF MODIFIED EDITION: ANNA HLUSAK

@RestController
@RequestMapping("/players")
public class PlayerController {

    // Note that there is only ONE instance of PeopleController in
    // Springboot system.
    private final Map<String, Player> players = new HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input.
    // Springboot automatically converts the list to JSON format
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping
    public List<Player> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping
    public Player addPlayer(@RequestBody Player player) {
        players.put(player.getUsername(), player);
        return player;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createPerson(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    // THIS IS THE READ **AND GET** OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // Note: To READ we use GET method
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/{username}")
    public Player getPlayer(@PathVariable String username) {
        return players.get(username);
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/{username}")
    public Player updatePlayer(@PathVariable String username, @RequestBody Player updated) {
        players.put(username, updated);
        return updated;
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    @DeleteMapping("/{username}")
    public Player deletePlayer(@PathVariable String username) {
        return players.remove(username);
    }

    // EXTRA FEATURE - Search players by their role
    // Example: GET /players/role/Seeker
    // This will return all players whose role is "Seeker"
    @GetMapping("/role/{role}")
    public List<Player> findByRole(@PathVariable String role) {
        List<Player> result = new ArrayList<>();
        for (Player p : players.values()) {
            if (p.getRole().equalsIgnoreCase(role)) {
                result.add(p);
            }
        }
        return result;
    }

    // EXTRA FEATURE - Level up a player
    // Example: PUT /players/Anna/level-up
    // This will increase Anna's level by 1 (e.g., from Level 1 → Level 2)
    // and return a message confirming the level-up
    @PutMapping("/{username}/level-up")
    public String levelUp(@PathVariable String username) {
        Player p = players.get(username);
        if (p != null) {
            p.setLevel(p.getLevel() + 1);
            return username + " leveled up! Now level " + p.getLevel();
        }
        return "Player " + username + " not found.";
    }

    // EXTRA FEATURE - Search for a player by name
    // Example:
    @GetMapping("/search")
    public List<Player> searchPlayers(@RequestParam("name") String name) {
        List<Player> result = new ArrayList<>();
        for (Player p : players.values()) {
            if (p.getUsername().contains(name) || p.getRole().contains(name)) {
                result.add(p);
            }
        }
        return result;
    }
} // end of people controller

