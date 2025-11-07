package com.mimicry.Lobbies;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class LobbiesSession {

    private final Lobbies lobbyEntity;
    private final Map<Long, Consumer<Object>> playerSockets = new ConcurrentHashMap<>();

    public LobbiesSession(Lobbies lobbyEntity) {
        this.lobbyEntity = lobbyEntity;
    }

    public void addPlayer(Long userId, Consumer<Object> sendFunction) {
        playerSockets.put(userId, sendFunction);
    }

    public void removePlayer(Long userId) {
        playerSockets.remove(userId);
    }

    public void broadcastToAll(Object message) {
        playerSockets.values().forEach(send -> send.accept(message));
    }

    public Lobbies getLobbyEntity() {
        return lobbyEntity;
    }
}
