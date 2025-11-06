package com.mimicry.Game.Controllers;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Domain.PlayerSessionData;
import com.mimicry.Game.Service.GameActionHandler;
import com.mimicry.Game.Service.GameSessionManager;
import com.mimicry.Lobbies.LobbiesDTOs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * Handles all real-time gameplay interactions between connected clients and the server
 * through WebSocket-based message endpoints.
 *
 * This controller acts as the communication bridge between players and the active game session.
 * It listens for client messages (such as player movement, combat actions, and interactions)
 * and delegates game logic updates to the appropriate {@link GameSession} via the
 * {@link GameSessionManager}.
 *
 * Responsibilities
 *     Receives and processes player movement events.
 *     Handles attack actions and calculates targets within range.
 *     Validates and broadcasts chest-opening interactions.
 *     Relays generic in-game actions or events to subscribed clients.
 *
 * WebSocket Topics
 *     Client → Server: via {@code /app/game/**} endpoints defined by {@link MessageMapping} annotations.
 *     Server → Clients: broadcasts to {@code /topic/game/{gameId}/events} using {@link SimpMessagingTemplate}.
 *
 * Thread Safety
 * Each message handler delegates operations to thread-safe components like
 * {@link GameSessionManager} and uses concurrent data structures within the game session.
 * No shared mutable state is modified directly inside this controller.
 *
 * Author: Anna Hlusak
 **/
@Slf4j
@Controller
@RequiredArgsConstructor
public class GameWebSocketController {

    private final GameSessionManager sessionManager;
    private final GameActionHandler actionHandler;
    private final SimpMessagingTemplate messaging;

    /**
     * Handles player movement updates sent by clients.
     *
     * When a {@link LobbiesDTOs.MovementRequest} is received, the player’s position and
     * facing direction are updated within the active {@link GameSession}.
     *
     * @param req the incoming movement data containing player ID, game ID, and new position
     */
    @MessageMapping("/game/move")
    public void handleMove(@Payload LobbiesDTOs.MovementRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) {
            log.warn("Movement request for non-existent game {}", req.getGameId());
            return;
        }
        // Prevent dead players from moving
        PlayerSessionData player = session.getPlayers().get(req.getUserId());
        if (player == null || !player.isAlive()) {
            log.debug("Player {} cannot move - dead or not found", req.getUserId());
            return;
        }

        session.updatePlayerPosition(req.getUserId(), req.getPosition(), req.getDirection());
    }

    /**
     * Handles attack actions initiated by players.
     *
     * The server identifies other players within a fixed range (2f units)
     * and broadcasts an attack event containing the attacker and affected targets
     * to all subscribed clients.
     *
     * @param req the attack request containing player and game context
     */
    @MessageMapping("/game/attack")
    public void handleAttack(@Payload LobbiesDTOs.AttackRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) {
            log.warn("Monster attack request for non-existent game {}", req.getGameId());
            return;
        }

        actionHandler.handleAttack(session, req.getUserId(), req.getMonsterId(), 2f);

//        var inRange = session.findPlayersInRange(req.getUserId(), 2f);
//        messaging.convertAndSend("/topic/game/" + req.getGameId() + "/events",
//                Map.of("type", "ATTACK", "attacker", req.getUserId(), "targets", inRange));
    }

    /**
     * Handles chest-opening interactions triggered by players.
     *
     * Validates that the player is within interaction range of the specified chest,
     * then broadcasts a chest-opened event to all players in the same game session.
     *
     * @param req the chest open request containing user ID, chest ID, and game ID
     */
    @MessageMapping("/game/chest/open")
    public void openChest(@Payload LobbiesDTOs.ChestOpenRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) {
            log.warn("Chest open request for non-existent game {}", req.getGameId());
            return;
        }

        actionHandler.handleChestOpen(session, req.getUserId(), req.getChestId());

//        boolean inRange = session.isInRange(req.getUserId(), req.getChestId(), 2f);
//        if (inRange) {
//            messaging.convertAndSend("/topic/game/" + req.getGameId() + "/events",
//                    Map.of("type", "CHEST_OPENED", "userId", req.getUserId(), "chestId", req.getChestId()));
        }
    }