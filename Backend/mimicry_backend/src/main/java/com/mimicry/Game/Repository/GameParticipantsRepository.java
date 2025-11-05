package com.mimicry.Game.Repository;

import com.mimicry.Game.Model.GameParticipants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Author: Anna Hlusak
 *
 * Contains the repository functions belonging to GameParticipants.
 */
@Repository
public interface GameParticipantsRepository extends JpaRepository<GameParticipants, Long> {

    Optional<GameParticipants> findByGame_GameIdAndUser_Id(Long gameId, Long userId);

    List<GameParticipants> findByGame_GameId(Long gameId);

    boolean existsByGame_GameIdAndUser_Id(Long gameId, Long userId);
}
