package com.mimicry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Author: Abby Taylor
 * Date: 10/03/2025
 *
 * Main class for Mimicry application. Enables scanning and registering of all components, entities,
 * and repositories across the project, including Users, Lobbies, Beastiary, Monster, Profile, and Friendship.
 *
 * Run this class via mvn or IDE. Postman can be used to test endpoints on PORT 8080.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.mimicry.User",
        "com.mimicry.UserStats",
        "com.mimicry.Lobbies",
        "com.mimicry.LobbyParticipants",
        "com.mimicry.Beastiary",
        "com.mimicry.Monster",
        "com.mimicry.Profile",
        "com.mimicry.Friendship",
        "com.mimicry.Maps",
        "com.mimicry.Game",
        "com.mimicry.GameParticipants",
        "com.mimicry.GameScoreEvents",
        "com.mimicry.LobbyParticipants"
})
@EnableJpaRepositories(basePackages = {
        "com.mimicry.User",
        "com.mimicry.UserStats",
        "com.mimicry.Lobbies",
        "com.mimicry.LobbyParticipants",
        "com.mimicry.Beastiary",
        "com.mimicry.Monster",
        "com.mimicry.Profile",
        "com.mimicry.Friendship",
        "com.mimicry.Maps",
        "com.mimicry.Game",
        "com.mimicry.GameParticipants",
        "com.mimicry.GameScoreEvents",
})
@EntityScan(basePackages = {
        "com.mimicry.User",
        "com.mimicry.UserStats",
        "com.mimicry.Lobbies",
        "com.mimicry.LobbyParticipants",
        "com.mimicry.Beastiary",
        "com.mimicry.Monster",
        "com.mimicry.Profile",
        "com.mimicry.Friendship",
        "com.mimicry.Maps",
        "com.mimicry.Game",
        "com.mimicry.GameParticipants",
        "com.mimicry.GameScoreEvents",
})
public class MimicryMain {
    public static void main(String[] args) {
        SpringApplication.run(MimicryMain.class, args);
    }
}
