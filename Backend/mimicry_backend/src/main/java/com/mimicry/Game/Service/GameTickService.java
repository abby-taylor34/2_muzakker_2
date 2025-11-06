package com.mimicry.Game.Service;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Repository.GameRepository;
import com.mimicry.Game.Repository.GameParticipantsRepository;
import com.mimicry.UserStats.GameResult;
import com.mimicry.UserStats.UserStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Continuously manages and updates active game sessions in real time.
 *
 * This service runs on a fixed schedule, handling:
 * - State updates (10 ticks per second)
 * - Player XP progression
 * - Periodic persistence to database (every 30 seconds)
 * - Broadcast events to connected clients
 * - Game completion detection and cleanup
 *
 * Acts as the primary tick loop for all ongoing games.
 *
 * Performance Optimizations:
 * - Reduced DB writes from 1/second to 1/30 seconds
 * - Important events (chest opens, kills) are persisted immediately in GameActionHandler
 * - Checkpoint saves every 30 seconds catch any sync drift
 * - Uses TaskScheduler instead of raw threads for cleanup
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
    private final TaskScheduler taskScheduler;

    /**
     * Processes all active game sessions at a fixed rate of 10 ticks per second.
     *
     * Each tick:
     * 1. Updates in-game logic (time tracking, phase transitions)
     * 2. Broadcasts state changes to all clients
     * 3. Persists player progress every 30 seconds (checkpoint save)
     * 4. Checks for game completion and triggers end-game logic
     */
    @Scheduled(fixedRate = 100) // 10 ticks per second (100ms interval)
    public void tick() {
        sessionManager.getAllActiveSessions().forEach((gameId, session) -> {
            if (!session.isActive()) return;

            try {
                // 1. Update game state (time tracking, no passive XP)
                session.tick();

                // 2. Broadcast state to all clients
                broadcastTickUpdate(session);

                // 3. Persist to DB every 30 seconds (300 ticks) instead of every second
                //    Important events are already persisted immediately in GameActionHandler
                if (session.getTickCount() % 300 == 0) {
                    persistSessionState(session);
                    log.debug("Checkpoint save for game {} at tick {}",
                            gameId, session.getTickCount());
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
     *
     * Includes:
     * - Current tick count
     * - All player states (position, HP, XP, alive status)
     *
     * Clients use this to update their local game state visualization.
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
     *
     * This is a checkpoint save every 30 seconds to catch any drift between
     * in-memory state and database state. Important events (chest opens,
     * monster kills) are already persisted immediately in GameActionHandler.
     *
     * Helps ensure progress is not lost during extended play sessions or
     * unexpected server shutdowns.
     *
     * @param session the game session being persisted
     */
    private void persistSessionState(GameSession session) {
        session.getPlayers().forEach((playerId, sessionData) -> {
            gameParticipantsRepository.findByGame_GameIdAndUser_Id(
                            session.getGameId(), playerId)
                    .ifPresent(gp -> {
                        gp.setExperienceGained(sessionData.getXp());
                        gameParticipantsRepository.save(gp);
                    });
        });
    }

    /**
     * Handles all cleanup and result calculation once a session concludes.
     *
     * Steps performed:
     * 1. Calculates final XP for all players
     * 2. Persists final stats to database
     * 3. Updates global user stats (total XP, games played, etc.)
     * 4. Broadcasts game summary to all clients
     * 5. Schedules session cleanup after 10 seconds (allows clients to view results)
     *
     * Uses TaskScheduler instead of raw threads for proper resource management.
     *
     * @param session the completed game session
     */
    private void handleGameEnd(GameSession session) {
        Map<Long, Integer> finalXP = session.calculateFinalXP();

        log.info("Game {} ended. Processing final results for {} players",
                session.getGameId(), finalXP.size());

        // Update each player's stats
        finalXP.forEach((playerId, xpGained) -> {
            gameParticipantsRepository.findByGame_GameIdAndUser_Id(
                            session.getGameId(), playerId)
                    .ifPresent(gp -> {
                        // Final XP save
                        gp.setExperienceGained(xpGained);
                        gameParticipantsRepository.save(gp);

                        // Update global UserStats
                        GameResult result = new GameResult.Builder()
                                .setExperienceGained(xpGained)
                                .setScore(xpGained)
                                .setGameDurationSeconds(session.getRoundDurationSeconds())
                                .build();
                        userStatsService.updateStatsAfterGame(playerId, result);

                        log.debug("Final stats saved for player {} in game {}: {} XP",
                                playerId, session.getGameId(), xpGained);
                    });
        });

        // Broadcast summary to all clients
        Map<String, Object> summary = new HashMap<>();
        summary.put("type", "GAME_SUMMARY");
        summary.put("finalXP", finalXP);

        messagingTemplate.convertAndSend(
                "/topic/game/" + session.getGameId() + "/events",
                summary
        );

        log.info("Game {} summary broadcast complete", session.getGameId());

        // Schedule cleanup after 10 seconds (using TaskScheduler, not raw threads)
        taskScheduler.schedule(
                () -> {
                    sessionManager.endSession(session.getGameId());
                    log.info("Game {} session cleaned up from memory", session.getGameId());
                },
                Instant.now().plusSeconds(10)
        );
    }
}