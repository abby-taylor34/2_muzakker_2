package com.mimicry.Game.Service;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.Game.Repository.GameParticipantsRepository;
import com.mimicry.UserStats.GameResult;
import com.mimicry.UserStats.UserStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Continuously manages and updates active game sessions in real time.
 * This service runs on a fixed schedule, handling state updates, player XP progression,
 * persistence to the database, and broadcast events to connected clients.
 *
 * Acts as the primary tick loop for all ongoing games.
 *
 * Author: Anna Hlusak
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameTickService {

    private final GameSessionManager sessionManager;
    private final SimpMessagingTemplate messagingTemplate;
    private final GameParticipantsRepository gameParticipantsRepository;
    private final UserStatsService userStatsService;
    private final GameRepository gameRepository;

    /**
     * Processes all active game sessions at a fixed rate of 10 ticks per second.
     * Each tick updates in-game logic, broadcasts state changes, persists player progress,
     * and checks for game completion.
     */
    @Scheduled(fixedRate = 100) // 10 ticks per second
    public void tick() {
        sessionManager.getAllActiveSessions().forEach((gameId, session) -> {
            if (!session.isActive()) return;

            try {
                // 1. Update game state
                session.tick();

                // 2. Broadcast state to all clients
                broadcastTickUpdate(session);

                // 3. Persist to DB every 10 ticks (1 second)
                if (session.getTickCount() % 10 == 0) {
                    persistSessionState(session);
                }

                // 4. Check if game ended
                if (session.isEnded()) {
                    handleGameEnd(session);
                }

            } catch (Exception e) {
                log.error("Error processing tick for game {}", gameId, e);
            }
        });
    }

    /**
     * Broadcasts current game tick data to all clients in the session.
     * Includes tick count and current player states.
     *
     * @param session the active game session to broadcast
     */
    private void broadcastTickUpdate(GameSession session) {
        Map<String, Object> tickData = new HashMap<>();
        tickData.put("type", "TICK_UPDATE");
        tickData.put("tick", session.getTickCount());
        tickData.put("players", session.getPlayers().values());

        messagingTemplate.convertAndSend(
                "/topic/game/" + session.getGameId() + "/events",
                tickData
        );
    }

    /**
     * Saves each player's current experience to the database periodically.
     * Helps ensure progress is not lost during extended play sessions.
     *
     * @param session the game session being persisted
     */
    private void persistSessionState(GameSession session) {
        session.getPlayers().forEach((playerId, sessionData) -> {
            gameParticipantsRepository.findByGame_GameIdAndUser_Id(session.getGameId(), playerId)
                    .ifPresent(gp -> {
                        gp.setExperienceGained(sessionData.getXp());
                        gameParticipantsRepository.save(gp);
                    });
        });
    }

    /**
     * Handles all cleanup and result calculation once a session concludes.
     * Updates player experience, persists final scores, sends summary data to clients,
     * and terminates the session after a short delay.
     *
     * @param session the completed game session
     */
    private void handleGameEnd(GameSession session) {
        Map<Long, Integer> finalXP = session.calculateFinalXP();

        // Update each player's stats
        finalXP.forEach((playerId, xpGained) -> {
            gameParticipantsRepository.findByGame_GameIdAndUser_Id(session.getGameId(), playerId)
                    .ifPresent(gp -> {
                        gp.setExperienceGained(xpGained);
                        gameParticipantsRepository.save(gp);

                        // Update UserStats
                        GameResult result = new GameResult.Builder()
                                .setExperienceGained(xpGained)
                                .setScore(xpGained)
                                .setGameDurationSeconds(session.getRoundDurationSeconds())
                                .build();

                        userStatsService.updateStatsAfterGame(playerId, result);
                    });
        });

        // Broadcast summary
        Map<String, Object> summary = new HashMap<>();
        summary.put("type", "GAME_SUMMARY");
        summary.put("finalXP", finalXP);

        messagingTemplate.convertAndSend(
                "/topic/game/" + session.getGameId() + "/events",
                summary
        );

        // Clean up after 10 seconds
        new Thread(() -> {
            try {
                Thread.sleep(10000);
                sessionManager.endSession(session.getGameId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}