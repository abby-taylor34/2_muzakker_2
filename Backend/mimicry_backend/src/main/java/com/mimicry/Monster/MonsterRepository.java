package com.mimicry.Monster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for accessing Monster entities in the database.
 * Extends JpaRepository to provide standard CRUD operations.
 * Additional query methods can be defined by following Spring Data JPA conventions.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Repository
public interface MonsterRepository extends JpaRepository<Monster, Long> {

    /**
     * Find a monster by its name. Returns an Optional in case no monster is found.
     * @param name
     */
    Optional<Monster> findByName(String name);

    /**
     * Check if a monster exists by its name. Returns true if present.
     * @param name
     */
    boolean existsByName(String name);
}
