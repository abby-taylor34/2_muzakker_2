package com.mimicry.GameScoreEvents;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Author: Anna Hlusak
 *
 * Repository for accessing score events recorded during a game.
 * Supports lookups by game or by a specific player within a game.
 */
@Repository
public interface GameScoreEventsRepository extends JpaRepository<GameScoreEvents, Long> {
    List<GameScoreEvents> findByGame_GameId(Long gameId);
    List<GameScoreEvents> findByGame_GameIdAndUser_UserId(Long gameId, Long userId);
}
