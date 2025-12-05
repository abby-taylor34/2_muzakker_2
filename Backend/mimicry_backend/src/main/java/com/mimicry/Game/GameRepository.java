package com.mimicry.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on {@link Game} entities.
 *
 * This interface extends Spring Data JPA’s {@link JpaRepository}, providing
 * built-in support for common persistence operations such as saving, deleting,
 * and retrieving games by ID. Custom query methods can be added here if needed.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Finds all games with the specified status.
     *
     * <p>This method allows filtering games based on their current lifecycle state,
     * such as "ACTIVE", "INACTIVE", "WAITING", or "ENDED".</p>
     *
     * @param status the status string to match against
     * @return a list of {@link Game} entities with the given status
     */
    List<Game> findByStatus(Game.GameStatus status);

}
