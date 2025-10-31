package com.mimicry.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository creates connection between mySQL and the current IntelliJ project.
 * The interface allows for certain checks and functions to exist, as well as incrementing the unique com.mimicry.com.mimicry.Lobbies.Lobbies.User id.
 */
@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    //checks for if the username or email already exist
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    //checks for if the username or email already exist in a different user object
    boolean existsByUsernameAndIdNot(String username, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);
    //find the user by their username
    Optional<User> findByUsername(String username);
}
