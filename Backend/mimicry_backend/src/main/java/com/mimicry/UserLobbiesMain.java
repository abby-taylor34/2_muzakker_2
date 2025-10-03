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
 * This main class finds the functionalities for User and Lobbies, making sure to enable and add the components
 * in the beginning to give fully simultaneous motion.
 *
 * To run this class, build and run the mvn as normal and press run on this main file. It should compile and then use
 * Postman for editing as normal for BOTH User and Lobbies table on PORT 8080.
 *
 * This main class currently only spans across Users and Lobbies implements but can be added to more for Beastiary and Monster.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.mimicry.User", "com.mimicry.Lobbies"})
@EnableJpaRepositories(basePackages = {"com.mimicry.User", "com.mimicry.Lobbies"})
@EntityScan(basePackages = {"com.mimicry.User", "com.mimicry.Lobbies"})
public class UserLobbiesMain {
    public static void main(String[] args) {
        SpringApplication.run(UserLobbiesMain.class, args);
    }
}
