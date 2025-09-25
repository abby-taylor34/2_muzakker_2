/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.health.HealthRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @Modified By Tanmay Ghosh
 * @Modified By Vivek Bengre
 */
// AUTHOR OF MODIFIED CODE: ANNA HLUSAK
@RestController
@RequestMapping("/health")   // 👈 base path added to avoid conflict with WelcomeController
public class HealthController {

    @Autowired
    private HealthRepository healthRepository;

    private final Logger logger = LoggerFactory.getLogger(HealthController.class);

    // Create dummy players with HP
    @GetMapping("/create")
    public String createDummyData() {
        healthRepository.save(new Health("Anna", 100));
        healthRepository.save(new Health("Cole", 120));
        healthRepository.save(new Health("Jordan", 80));
        healthRepository.save(new Health("Taylor", 90));
        return "Dummy players created with starting HP!";
    }

    // Get all player HP
    @GetMapping
    public List<Health> getAllHealth() {
        logger.info("Fetching all health records");
        return healthRepository.findAll();
    }

    // Get specific player's HP
    @GetMapping("/{id}")
    public Optional<Health> getHealthById(@PathVariable("id") int id) {
        return healthRepository.findById(id);
    }

    // Damage a player
    @PutMapping("/{id}/damage/{amount}")
    public String damagePlayer(@PathVariable int id, @PathVariable int amount) {
        Optional<Health> optionalHealth = healthRepository.findById(id);
        if (optionalHealth.isPresent()) {
            Health health = optionalHealth.get();
            health.setHp(Math.max(0, health.getHp() - amount));
            healthRepository.save(health);
            return health.getPlayerName() + " took " + amount + " damage! Remaining HP: " + health.getHp();
        }
        return "Player not found.";
    }

    // Heal a player
    @PutMapping("/{id}/heal/{amount}")
    public String healPlayer(@PathVariable int id, @PathVariable int amount) {
        Optional<Health> optionalHealth = healthRepository.findById(id);
        if (optionalHealth.isPresent()) {
            Health health = optionalHealth.get();
            health.setHp(health.getHp() + amount);
            healthRepository.save(health);
            return health.getPlayerName() + " healed for " + amount + "! Current HP: " + health.getHp();
        }
        return "Player not found.";
    }

    // Reset HP (for respawn)
    @PutMapping("/{id}/reset")
    public String resetPlayer(@PathVariable int id) {
        Optional<Health> optionalHealth = healthRepository.findById(id);
        if (optionalHealth.isPresent()) {
            Health health = optionalHealth.get();
            health.setHp(100);
            healthRepository.save(health);
            return health.getPlayerName() + " has respawned with full HP!";
        }
        return "Player not found.";
    }
}
