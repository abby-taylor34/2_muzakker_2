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

    private static final String TAG = "GameWebSocketManager";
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
        if (webSocketClient == null || !webSocketClient.isOpen()) {
            Log.w(TAG, "WebSocket not connected. Movement update skipped.");
            return;
        }

        try {
            JSONObject message = new JSONObject();
            message.put("action", "move");
            message.put("userId", userId);
            message.put("gameId", gameId);
            message.put("direction", direction);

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

    public void sendAttackUpdate(boolean intersects, long gameId, long attackerId, long victimId){
        try {
            JSONObject message = new JSONObject();
        } catch (Exception e) {
            Log.e(TAG, "Error sending movement", e);
        }


    }

    /**
     * Send player attack to server
     * CORRECTED to match backend expectations
     */
    public void sendPlayerAttack(Long attackerId, Long targetId, Long gameId) {
        if (webSocketClient == null || !webSocketClient.isOpen()) {
            Log.w(TAG, "WebSocket not connected. Attack skipped.");
            return;
        }

        try {
            JSONObject message = new JSONObject();

            // Backend expects "attack" action
            message.put("action", "attack");

            // Backend expects "userId" not "attackerId"
            message.put("userId", attackerId);

            message.put("gameId", gameId);

            // Backend expects "target" not "targetId"
            // NOTE: Backend currently ignores this and does server-side hit detection
            System.out.println(targetId);
            if (targetId != null) {
                message.put("target", targetId);
            }

            String jsonString = message.toString();

            Log.d(TAG, "==========================================");
            Log.d(TAG, "SENDING ATTACK MESSAGE:");
            Log.d(TAG, jsonString);
            Log.d(TAG, "==========================================");

            webSocketClient.send(jsonString);

        } catch (Exception e) {
            Log.e(TAG, "Error sending player attack", e);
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