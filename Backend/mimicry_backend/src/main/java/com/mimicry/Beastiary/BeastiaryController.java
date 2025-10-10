package com.mimicry.Beastiary;

import com.mimicry.Monster.Monster;
import com.mimicry.Monster.MonsterRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for managing a player's Beastiary.
 * Handles discovery of monsters, tracking kill counts, and resetting entries.
 * Provides endpoints to retrieve, update, and delete Beastiary data for specific players.
 *
 * AUTHOR: ANNA HLUSAK
 */
@RestController
@RequestMapping("/beastiary")
public class BeastiaryController {

    @Autowired
    private BeastiaryRepository beastiaryRepository;

    @Autowired
    private MonsterRepository monsterRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Returns a list of all monsters for a given player, including both discovered and undiscovered monsters.
     * Each entry contains monster information along with discovery status and kill count.
     *
     * @param playerId The ID of the player whose Beastiary is requested
     * @return ResponseEntity containing a list of maps with monster data
     */
    @GetMapping("/player/{playerId}")
    public ResponseEntity<List<Map<String, Object>>> getBeastiary(@PathVariable Long playerId) {
        User player = userRepository.findById(playerId).orElse(null);
        if (player == null) {
            return ResponseEntity.badRequest().body(null);
        }

        List<Monster> allMonsters = monsterRepository.findAll();
        List<Beastiary> discovered = beastiaryRepository.findByPlayer(player);

        Map<Long, Beastiary> discoveredMap = discovered.stream()
                .collect(Collectors.toMap(pb -> pb.getMonster().getId(), pb -> pb));

        List<Map<String, Object>> response = new ArrayList<>();
        for (Monster m : allMonsters) {
            Map<String, Object> monsterData = new LinkedHashMap<>();
            monsterData.put("id", m.getId());
            monsterData.put("name", m.getName());
            monsterData.put("description", m.getDescription());
            monsterData.put("item", m.getItem());
            monsterData.put("beastImgPath", m.getBeastImgPath());
            monsterData.put("itemImgPath", m.getItemImgPath());

            if (discoveredMap.containsKey(m.getId())) {
                monsterData.put("discovered", true);
                monsterData.put("killCount", discoveredMap.get(m.getId()).getKillCount());
            } else {
                monsterData.put("discovered", false);
                monsterData.put("killCount", 0);
            }
            response.add(monsterData);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Records that a player has discovered a new monster.
     * If the monster has already been discovered, returns a message indicating so.
     *
     * @param playerId The ID of the player
     * @param monsterId The ID of the monster
     * @return ResponseEntity with a success or error message
     */
    @PostMapping("/player/{playerId}/discover/{monsterId}")
    public ResponseEntity<String> discoverMonster(@PathVariable Long playerId, @PathVariable Long monsterId) {
        User player = userRepository.findById(playerId).orElse(null);
        Monster monster = monsterRepository.findById(monsterId).orElse(null);

        if (player == null || monster == null) {
            return ResponseEntity.badRequest().body("Player or monster not found.");
        }

        boolean alreadyDiscovered = beastiaryRepository.existsByPlayerAndMonster(player, monster);
        if (alreadyDiscovered) {
            return ResponseEntity.ok(player.getUsername() + " has already discovered " + monster.getName() + ".");
        }

        Beastiary entry = new Beastiary(player, monster);
        beastiaryRepository.save(entry);

        return ResponseEntity.ok(player.getUsername() + " discovered " + monster.getName() + "!");
    }

    /**
     * Increments the kill count for a specific monster in a player's Beastiary.
     * Returns an error if the monster has not been discovered yet.
     *
     * @param playerId The ID of the player
     * @param monsterId The ID of the monster
     * @return ResponseEntity with a success or error message
     */
    @PutMapping("/player/{playerId}/kill/{monsterId}")
    public ResponseEntity<String> incrementKillCount(@PathVariable Long playerId, @PathVariable Long monsterId) {
        User player = userRepository.findById(playerId).orElse(null);
        Monster monster = monsterRepository.findById(monsterId).orElse(null);

        if (player == null || monster == null) {
            return ResponseEntity.badRequest().body("Player or monster not found.");
        }

        Beastiary entry = beastiaryRepository.findByPlayerAndMonster(player, monster).orElse(null);
        if (entry == null) {
            return ResponseEntity.badRequest().body("com.mimicry.Monster not yet discovered.");
        }

        entry.incrementKillCount();
        beastiaryRepository.save(entry);
        return ResponseEntity.ok(player.getUsername() + " killed a(n) " + monster.getName() + "!");
    }

    /**
     * Deletes all Beastiary entries for a given player, effectively marking all monsters as undiscovered.
     *
     * @param playerId The ID of the player
     * @return ResponseEntity with a success or error message
     */
    @DeleteMapping("/player/{playerId}/erase-all")
    public ResponseEntity<String> eraseAll(@PathVariable Long playerId) {
        User player = userRepository.findById(playerId).orElse(null);
        if (player == null) {
            return ResponseEntity.status(404).body("Player not found.");
        }

        List<Beastiary> entries = beastiaryRepository.findByPlayer(player);
        if (entries.isEmpty()) {
            return ResponseEntity.ok("No discovered monsters to reset.");
        }

        beastiaryRepository.deleteAll(entries);

        return ResponseEntity.ok("All kills deleted and monsters marked as undiscovered.");
    }

    /**
     * Deletes a specific Beastiary entry for a player, resetting discovery and kill count for a single monster.
     *
     * @param playerId The ID of the player
     * @param monsterId The ID of the monster to reset
     * @return ResponseEntity with a success or error message
     */
    @DeleteMapping("/player/{playerId}/erase-specific/{monsterId}")
    public ResponseEntity<String> eraseSpecific(@PathVariable Long playerId, @PathVariable Long monsterId) {
        User player = userRepository.findById(playerId).orElse(null);
        Monster monster = monsterRepository.findById(monsterId).orElse(null);

        if (player == null || monster == null) {
            return ResponseEntity.status(404).body("Player or monster not found.");
        }

        Optional<Beastiary> entryOpt = beastiaryRepository.findByPlayerAndMonster(player, monster);
        if (entryOpt.isEmpty()) {
            return ResponseEntity.ok(player.getUsername() + " has not discovered " + monster.getName() + ".");
        }

        beastiaryRepository.delete(entryOpt.get());

        return ResponseEntity.ok("Kills deleted for " + monster.getName() + " and " + monster.getName() + " marked as undiscovered for " + player.getUsername() + ".");
    }



}