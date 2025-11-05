package com.mimicry.Game.Service;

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
     * @param attackerId the player ID initiating the attack
     * @param range      the effective attack range (in map units)
     */
    public void handleAttack(GameSession session, Long attackerId, float range) {
        List<PlayerSessionData> targets = session.findPlayersInRange(attackerId, range);
        if (targets.isEmpty()) return;

        for (PlayerSessionData target : targets) {
            target.setHp(Math.max(0, target.getHp() - 25));
            if (!target.isAlive()) {
                participantsService.markPlayerDead(session.getGameId(), target.getPlayerId());
            }
        }

        messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                Map.of("type", "ATTACK", "attacker", attackerId, "targets", targets));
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
        boolean inRange = session.isInRange(playerId, chestId, 2f);
        if (!inRange) return;

        messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                Map.of("type", "CHEST_OPENED", "playerId", playerId, "chestId", chestId));
    }
}
