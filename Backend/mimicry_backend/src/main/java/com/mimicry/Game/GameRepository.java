package com.mimicry.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Author: Anna Hlusak
 *
 * (JAVADOC DESCRIPTION HERE)
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
}
