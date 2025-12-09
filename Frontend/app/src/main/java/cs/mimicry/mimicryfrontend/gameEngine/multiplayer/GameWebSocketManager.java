package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.userModel;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebsocketListener;

/**
 * Manages WebSocket connections and distributes events to registered listeners.
 * This class acts as a central hub for all WebSocket communication.
 */
public class GameWebSocketManager {

    private static final String TAG = "LobbyWebSocketManager";
    private static GameWebSocketManager instance;
    private GameWebSocketClient webSocketClient;
    private GameWebSocketListener listener;

    private GameWebSocketManager() {}

    /**
     * Synchronized lobbyWebSocketManager which creates a new instance
     * @return
     */
    public static synchronized GameWebSocketManager getInstance() {
        if (instance == null) {
            instance = new GameWebSocketManager();
        }
        return instance;
    }

    /**
     * Set the listener to receive WebSocket events
     */
    public void setGameWebSocketListener(GameWebSocketListener listener) {
        this.listener = listener;
        Log.d(TAG, "Listener set: " + (listener != null ? listener.getClass().getSimpleName() : "null"));
    }

    /**
     * Establish WebSocket connection to the server
     */
    public void connectWebSocket(URI serverUri) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            Log.d(TAG, "WebSocket already connected");
            return;
        }

        Log.d(TAG, "Connecting to WebSocket: " + serverUri);
        webSocketClient = new GameWebSocketManager.GameWebSocketClient(serverUri);
        webSocketClient.connect();
    }

    /**
     * Disconnect and cleanup WebSocket connection
     */
    public static void disconnectWebSocket() {
        if (instance != null && instance.webSocketClient != null) {
            Log.d(TAG, "Disconnecting WebSocket");
            instance.webSocketClient.close();
            instance.webSocketClient = null;
        }
    }

    /**
     * Check if WebSocket is currently connected
     */
    public boolean isConnected() {
        return webSocketClient != null && webSocketClient.isOpen();
    }

    // CORRECT format based on GameWebSocketHandler.java
    public void sendMovementUpdate(Long userId, Long gameId, float x, float y, int direction) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "move");
            message.put("userId", userId);
            message.put("gameId", gameId);
            message.put("direction", direction);

            // Position as nested object
            JSONObject position = new JSONObject();
            position.put("x", x);
            position.put("y", y);
            message.put("position", position);

            webSocketClient.send(message.toString());
            Log.d(TAG, "Sent movement: " + message.toString());
        } catch (Exception e) {
            Log.e(TAG, "Error sending movement", e);
        }
    }

    /**
     * Send attack WITH target (for hit detection)
     */
    public void sendPlayerAttack(Long attackerId, Long gameId, Long targetId,
                                 float x, float y, int direction) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "player_attack");
            message.put("attackerId", attackerId);
            message.put("targetId", targetId);
            message.put("gameId", gameId);
            message.put("direction", direction);

            JSONObject position = new JSONObject();
            position.put("x", x);
            position.put("y", y);
            message.put("position", position);

            if (webSocketClient != null && webSocketClient.isOpen()) {
                webSocketClient.send(message.toString());
                Log.d(TAG, "Sent player attack on target: " + targetId);
            } else {
                Log.w(TAG, "Cannot send attack - WebSocket not connected");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending player attack", e);
        }
    }

    /**
     * Send attack animation WITHOUT target (for misses)
     */
    public void sendAttackAnimation(Long userId, Long gameId, int direction) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "attack_animation");
            message.put("userId", userId);
            message.put("gameId", gameId);
            message.put("direction", direction);

            if (webSocketClient != null && webSocketClient.isOpen()) {
                webSocketClient.send(message.toString());
                Log.d(TAG, "Sent attack animation");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending attack animation", e);
        }
    }

    /**
     * Inner WebSocket Client class that handles the actual WebSocket connection
     */
    public class GameWebSocketClient extends WebSocketClient {
        public GameWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d(TAG, "WebSocket connection opened");
            Log.d(TAG, "Server HTTP status: " + handshakedata.getHttpStatus());

            if (listener != null) {
                listener.onWebSocketOpen(handshakedata);
            } else {
                Log.w(TAG, "No listener set for onOpen event");
            }
        }

        @Override
        public void onMessage(String message) {
            Log.d(TAG, "WebSocket message received: " + message);

            if (listener != null) {
                try {
                    listener.onWebSocketMessage(message);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            } else {
                Log.w(TAG, "No listener set for message: " + message);
            }
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            String initiator = remote ? "server" : "client";
            Log.d(TAG, "WebSocket closed by " + initiator + " - Code: " + code + ", Reason: " + reason);

            if (listener != null) {
                listener.onWebSocketClose(code, reason, remote);
            }
        }

        @Override
        public void onError(Exception ex) {
            Log.e(TAG, "WebSocket error occurred", ex);

            if (listener != null) {
                listener.onWebSocketError(ex);
            } else {
                Log.e(TAG, "No listener set to handle error");
            }
        }
    }

    /**
     * Get the current WebSocket connection state for debugging
     */
    public String getConnectionState() {
        if (webSocketClient == null) {
            return "NOT_INITIALIZED";
        }

        if (webSocketClient.isOpen()) {
            return "CONNECTED";
        } else if (webSocketClient.isClosing()) {
            return "CLOSING";
        } else if (webSocketClient.isClosed()) {
            return "CLOSED";
        }

        return "UNKNOWN";
    }

    /**
     * Force reconnection (useful for error recovery)
     */
    public void reconnect(URI serverUri) {
        Log.d(TAG, "Reconnecting WebSocket...");
        disconnectWebSocket();

        // Small delay to ensure clean disconnection
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Log.e(TAG, "Reconnection delay interrupted", e);
        }

        connectWebSocket(serverUri);
    }
}