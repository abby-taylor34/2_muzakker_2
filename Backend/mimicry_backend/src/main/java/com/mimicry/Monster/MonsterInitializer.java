package com.mimicry.Monster;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class MonsterInitializer {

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

