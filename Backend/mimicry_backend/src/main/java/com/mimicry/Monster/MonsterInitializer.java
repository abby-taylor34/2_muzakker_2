package com.mimicry.Monster;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * Loads default Monster entries into the database when the application starts.
 * This initializer only inserts data if the monster table is empty.
 */
@Configuration
public class MonsterInitializer {

    /**
     * Creates a CommandLineRunner bean that initializes the monster table.
     * The runner checks whether any monsters exist in the repository.
     * If the table is empty, it loads a predefined set of default monsters.
     *
     * @param monsterRepository the repository used to store and retrieve Monster entities
     * @return a CommandLineRunner that performs the initialization at startup
     */
    @Bean
    CommandLineRunner init(MonsterRepository monsterRepository) {
        return args -> {

            // Only run when the table is empty
            if (monsterRepository.count() == 0) {
                monsterRepository.saveAll(Arrays.asList(Monster.defaultMonsters()));
                System.out.println("Default monsters loaded into the database.");
            }
        };
    }
}

