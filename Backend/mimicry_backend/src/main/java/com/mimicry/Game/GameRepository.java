package com.mimicry.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for performing CRUD operations on {@link Game} entities.
 *
 * This interface extends Spring Data JPA’s {@link JpaRepository}, providing
 * built-in support for common persistence operations such as saving, deleting,
 * and retrieving games by ID. Custom query methods can be added here if needed.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
}
