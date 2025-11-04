package com.mimicry.Game.Events;

import com.mimicry.Game.Domain.Game;
import com.mimicry.Game.Repository.GameScoreEventsRepository;
import com.mimicry.User.User;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Author: Anna Hlusak
 *
 * Handles logic for recording score events and updating a player's total score
 * in a specific game. When a score is awarded, a new GameScoreEvent is saved
 * and the corresponding participant's total score in GameParticipants is updated.
 **/
@Service
public class GameScoreEventsService {

    private final GameScoreEventsRepository scoringEventRepo;
    private final GameParticipantsRepository gameParticipantsRepo;

    public GameScoreEventsService(GameScoreEventsRepository scoringEventRepo,
                                  GameParticipantsRepository gameParticipantsRepo) {
        this.scoringEventRepo = scoringEventRepo;
        this.gameParticipantsRepo = gameParticipantsRepo;
    }

    @Transactional
    public void awardScore(Game game, User user, GameScoreType type, int baseValue) {

        GameScoreEvents event = new GameScoreEvents(game, user, type, baseValue);
        scoringEventRepo.save(event);

        GameParticipants participant =
                gameParticipantsRepo.findByGame_GameIdAndUser_Id(game.getGameId(), user.getId())
                        .orElseThrow(() -> new RuntimeException("Participant not found"));

        participant.setScore(participant.getScore() + baseValue);
        gameParticipantsRepo.save(participant);
    }
}
