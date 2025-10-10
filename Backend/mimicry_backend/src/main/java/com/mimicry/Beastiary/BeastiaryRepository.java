package com.mimicry.Beastiary;

import org.springframework.data.jpa.repository.JpaRepository;
import com.mimicry.User.User;
import com.mimicry.Monster.Monster;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Beastiary entries in the database.
 * Provides methods to query a player's Beastiary, check discoveries, and retrieve specific entries.
 * Extends JpaRepository to inherit standard CRUD operations.
 *
 * AUTHOR: ANNA HLUSAK
 */
public interface BeastiaryRepository extends JpaRepository<Beastiary, Long> {
    // Find all entries for a given player.
    List<Beastiary> findByPlayer(User player);

    // Find a specific monster for a player.
    Optional<Beastiary> findByPlayerAndMonster(User player, Monster monster);

    // Check if player already discovered this monster.
    boolean existsByPlayerAndMonster(User player, Monster monster);
}