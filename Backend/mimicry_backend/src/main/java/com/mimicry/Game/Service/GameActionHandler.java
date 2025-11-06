package com.mimicry.Game.Service;

import com.mimicry.Game.Domain.Entities.Chest;
import com.mimicry.Game.Domain.Entities.Monster;
import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Domain.PlayerSessionData;
import com.mimicry.Game.Service.GameParticipantsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Handles real-time gameplay logic within an active {@link GameSession}.
 *
 * This service processes core in-game events such as player attacks and chest interactions.
 * It is designed to encapsulate game logic away from WebSocket controllers, ensuring
 * that {@code GameWebSocketController} remains lightweight and focused solely on
 * network event routing.
 *
 * Responsibilities:
 *   Processes attack actions and updates player HP accordingly
 *   Determines which players are affected by an attack based on proximity
 *   Handles chest opening events and triggers in-game broadcast messages
 *   Publishes state updates to subscribed WebSocket topics for synchronization
 *
 * This class works closely with:
 *   {@link GameParticipantsService} — for persisting and tracking player st
 *   {@link SimpMessagingTemplate} — for dispatching real-time gameplay updates
 *   {@link GameSession} — for querying and modifying the active session state
 *
 * All public methods in this class are expected to be triggered by gameplay events,
 * typically through WebSocket requests handled by the controller layer.
 *
 * Author: Anna Hlusak
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GameActionHandler {

    private final GameParticipantsService participantsService;
    private final SimpMessagingTemplate messaging;

    /**
     * Handles a player attack event within a given {@link GameSession}.
     *
     * Identifies all players within the specified attack range of the attacker,
     * applies damage (default: 25 HP per hit), and updates game state accordingly.
     * If a player’s HP drops to zero or below, their session is marked as "dead"
     * via the {@link GameParticipantsService}.
     *
     * After processing the attack, this method broadcasts an event to
     * {@code /topic/game/{gameId}/events} containing the attack details
     * and affected targets.
     *
     * @param session    the active game session
     * @param playerId the player ID initiating the attack
     * @param range      the effective attack range (in map units)
     */
    public void handleAttack(GameSession session, Long playerId, String monsterId, float range) {

        // Validate player still exists and is alive
        PlayerSessionData player = session.getPlayers().get(playerId);
        if (player == null || !player.isAlive()) {
            log.warn("Invalid attack - player {} not found or dead in game {}",
                    playerId, session.getGameId());
            return;
        }

        // Check attack cooldown
        if (!player.canAttack()) {
            log.debug("Player {} attack on cooldown in game {}", playerId, session.getGameId());
            return;
        }

        // Validate monster exists and is alive
        Monster monster = (Monster) session.getEntity(monsterId);
        if (monster == null || monster.getHealth() <= 0) {
            log.warn("Invalid target - monster {} not found or dead in game {}",
                    monsterId, session.getGameId());
            return;
        }

        // Check range (2 units as of now, feel free to modify)
        if (!session.isInRange(playerId, monsterId, 2f)) {
            log.debug("Player {} out of range to attack monster {} in game {}",
                    playerId, monsterId, session.getGameId());
            return;
        }

        // Record attack, start cooldown
        player.recordAttack();

        // Deal damage! We can scale this when using items later
        int damage = 30;
        int newHealth = Math.max(0, monster.getHealth() - damage);
        monster.setHealth(newHealth);

        log.info("Player {} dealt {} damage to monster {} in game {} (HP: {} -> {})",
                playerId, damage, monsterId, session.getGameId(),
                monster.getHealth() + damage, newHealth);

        // Check if monster died
        if (newHealth == 0) {
            // Award XP to killer
            int xpReward = monster.getXpReward();
            player.setXp(player.getXp() + xpReward);

            // Persist XP immediately
            participantsService.addExperience(session.getGameId(), playerId, xpReward);

            // Broadcast kill event
             messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                Map.of(
                        "type", "MONSTER_KILLED",
                        "playerId", playerId,
                        "playerName", player.getUsername(),
                        "monsterId", monsterId,
                        "xpGained", xpReward,
                        "totalXp", player.getXp()
                ));
             } else {
            // Broadcast damage event
            messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                    Map.of(
                            "type", "MONSTER_DAMAGED",
                            "playerId", playerId,
                            "monsterId", monsterId,
                            "damageDealt", damage,
                            "remainingHealth", newHealth
                    ));
        }
    }

    /**
     * Handles a player’s attempt to open a chest in the game world.
     *
     * Validates that the player is within interaction range of the target chest.
     * If so, it broadcasts a {@code CHEST_OPENED} event to all clients
     * subscribed to the session’s WebSocket topic.
     *
     * @param session  the active game session
     * @param playerId the player attempting to open the chest
     * @param chestId  the unique ID of the target chest
     */
    public void handleChestOpen(GameSession session, Long playerId, String chestId) {
        // Validate player exists and is alive
        PlayerSessionData player = session.getPlayers().get(playerId);
        if (player == null || !player.isAlive()) {
            log.warn("Invalid chest open - player {} not found or dead in game {}",
                    playerId, session.getGameId());
            return;
        }

        // Validate chest exists
        Chest chest = (Chest) session.getEntity(chestId);
        if (chest == null) {
            log.warn("Chest {} not found in game {}", chestId, session.getGameId());
            return;
        }

        // Check if already opened
        if (chest.isOpened()) {
            log.debug("Chest {} already opened in game {}", chestId, session.getGameId());
            messaging.convertAndSend("/topic/game" + session.getGameId() + "/events/",
                    Map.of("type", "CHEST_ALREADY_OPENED", "chestId", chestId));
            return;
        }

        // Check range
        if (!session.isInRange(playerId, chestId, 2f)) {
            log.debug("Player {} out of range to open chest {} in game {}",
                    playerId, chestId, session.getGameId());
            return;
        }

        // Mark chest as opened
        chest.setOpened(true);

        // Calculate XP reward based on chest type
        int xpReward = chest.getType() == Chest.ChestType.MAIN ? 100 : 25;
        player.setXp(player.getXp() + xpReward);

        // Persist XP and mark main chest finder if applicable
        participantsService.addExperience(session.getGameId(), playerId, xpReward);

        boolean isMainChest = chest.getType() == Chest.ChestType.MAIN;
        if (isMainChest) {
            participantsService.markMainChestFound(session.getGameId(), playerId);
            log.info("MAIN CHEST found by player {} in game {}", playerId, session.getGameId());
        }

        // Broadcast event to all clients
        messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                Map.of(
                        "type", "CHEST_OPENED",
                        "playerId", playerId,
                        "playerName", player.getUsername(),
                        "chestId", chestId,
                        "chestType", chest.getType().toString(),
                        "xpGained", xpReward,
                        "totalXp", player.getXp(),
                        "isMainChest", isMainChest
                ));

//        messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
//                Map.of("type", "CHEST_OPENED", "playerId", playerId, "chestId", chestId));

    }
}
