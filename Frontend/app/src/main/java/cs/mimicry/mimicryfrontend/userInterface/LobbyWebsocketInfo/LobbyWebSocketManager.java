package cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;

/**
 * Manages WebSocket connections for lobby communication with the backend.
 * Singleton pattern ensures only one active connection at a time.
 *
 * Message format aligns with backend WebSocket expectations.
 */
public class LobbyWebSocketManager {
    private static final String TAG = "LobbyWebSocketManager";
    private static LobbyWebSocketManager instance;
    private LobbyWebSocketClient webSocketClient;
    private LobbyWebsocketListener listener;

    private LobbyWebSocketManager() {}

    public static synchronized LobbyWebSocketManager getInstance() {
        if (instance == null) {
            instance = new LobbyWebSocketManager();
        }
        return instance;
    }

    /**
     * Set the listener to receive WebSocket events
     */
    public void setWebSocketListener(LobbyWebsocketListener listener) {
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
        webSocketClient = new LobbyWebSocketClient(serverUri);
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

    /**
     * Send join lobby message
     * Backend expects: {"action": "join", "userId": 123, "lobbyCode": 456789}
     */
    public void sendJoinLobby(Long userId, int lobbyCode) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send join - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "join");
            json.put("userId", userId);
            json.put("lobbyCode", lobbyCode);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent join request: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating join message", e);
        }
    }

    /**
     * Send leave lobby message
     * Backend expects: {"action": "leave", "userId": 123}
     */
    public void sendLeaveLobby(Long userId) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send leave - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "leave");
            json.put("userId", userId);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent leave request: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating leave message", e);
        }
    }

    /**
     * Send ready status update
     * Backend expects: {"action": "ready", "userId": 123, "ready": true}
     */
    public void sendReadyStatus(Long userId, boolean ready) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send ready status - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "ready");
            json.put("userId", userId);
            json.put("ready", ready);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent ready status: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating ready message", e);
        }
    }

    /**
     * Send start game command (owner only)
     * Backend expects: {"action": "start", "lobbyCode": 456789}
     */
    public void sendStartGame(int lobbyCode) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send start game - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "start");
            json.put("lobbyCode", lobbyCode);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent start game request: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating start game message", e);
        }
    }

    /**
     * Send character selection
     * Backend expects: {"action": "select_character", "userId": 123, "character": "Knight"}
     */
    public void sendCharacterSelection(Long userId, String character) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send character selection - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "select_character");
            json.put("userId", userId);
            json.put("character", character);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent character selection: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating character selection message", e);
        }
    }

    /**
     * Send delete lobby command (owner only)
     * Backend expects: {"action": "delete", "lobbyCode": 456789}
     */
    public void sendDeleteLobby(int lobbyCode) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send delete lobby - WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "delete");
            json.put("lobbyCode", lobbyCode);

            String message = json.toString();
            webSocketClient.send(message);
            Log.d(TAG, "Sent delete lobby request: " + message);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating delete lobby message", e);
        }
    }

    /**
     * Send a generic message (for custom actions)
     */
    public void sendMessage(String message) {
        if (!isConnected()) {
            Log.e(TAG, "Cannot send message - WebSocket not connected");
            return;
        }

        webSocketClient.send(message);
        Log.d(TAG, "Sent custom message: " + message);
    }

    /**
     * Inner WebSocket Client class that handles the actual WebSocket connection
     */
    public class LobbyWebSocketClient extends WebSocketClient {
        public LobbyWebSocketClient(URI serverUri) {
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
                listener.onWebSocketMessage(message);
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