package com.mimicry.GameParticipants;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameParticipantsRepository extends JpaRepository<GameParticipants, Long> {

    Optional<GameParticipants> findByGame_GameIdAndUser_UserId(Long gameId, Long userId);

    List<GameParticipants> findByGame_GameId(Long gameId);

    boolean existsByGame_GameIdAndUser_UserId(Long gameId, Long userId);
}
