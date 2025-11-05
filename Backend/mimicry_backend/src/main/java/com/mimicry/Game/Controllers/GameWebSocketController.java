package com.mimicry.Game.Controllers;

import com.mimicry.Game.Domain.GameSession;
import com.mimicry.Game.Service.GameSessionManager;
import com.mimicry.Lobbies.LobbiesDTOs.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

/**
 * Handles the dynamic processes within each session of all games, including
 * movement, attacks, chest interactions, and handling actions.
 *
 * Author: Anna Hlusak
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class GameWebSocketController {

    private final GameSessionManager sessionManager;
    private final SimpMessagingTemplate messaging;

    @MessageMapping("/game/move")
    public void handleMove(@Payload MovementRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) return;
        session.updatePlayerPosition(req.getUserId(), req.getPosition(), req.getDirection());
    }

    @MessageMapping("/game/attack")
    public void handleAttack(@Payload AttackRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) return;
        var inRange = session.findPlayersInRange(req.getUserId(), 2f);
        messaging.convertAndSend("/topic/game/" + req.getGameId() + "/events",
                Map.of("type", "ATTACK", "attacker", req.getUserId(), "targets", inRange));
    }

    @MessageMapping("/game/chest/open")
    public void openChest(@Payload ChestOpenRequest req) {
        GameSession session = sessionManager.getSession(req.getGameId());
        if (session == null) return;

        boolean inRange = session.isInRange(req.getUserId(), req.getChestId(), 2f);
        if (inRange) {
            messaging.convertAndSend("/topic/game/" + req.getGameId() + "/events",
                    Map.of("type", "CHEST_OPENED", "userId", req.getUserId(), "chestId", req.getChestId()));
        }
    }

    @MessageMapping("/game/action")
    public void handleAction(@Payload GameActionRequest req) {
        messaging.convertAndSend("/topic/game/" + req.getGameId() + "/events",
                Map.of("type", req.getActionType(), "userId", req.getUserId(), "data", req.getData()));
    }
}
