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
 * Handles real-time gameplay logic such as attacks and interactions.
 * Keeps GameWebSocketController clean and reusable.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameActionHandler {

    private final GameParticipantsService participantsService;
    private final SimpMessagingTemplate messaging;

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

    public void handleChestOpen(GameSession session, Long playerId, String chestId) {
        boolean inRange = session.isInRange(playerId, chestId, 2f);
        if (!inRange) return;

        messaging.convertAndSend("/topic/game/" + session.getGameId() + "/events",
                Map.of("type", "CHEST_OPENED", "playerId", playerId, "chestId", chestId));
    }
}
