package com.mimicry.LobbyToGame;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void broadcastToLobby(Long lobbyId, Object message) {
        messagingTemplate.convertAndSend("/topic/lobby/" + lobbyId, message);
    }
}