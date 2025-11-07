package cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;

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

    public void setWebSocketListener(LobbyWebsocketListener listener) {
        this.listener = listener;
    }

    public void connectWebSocket(URI serverUri) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            Log.d(TAG, "WebSocket already connected");
            return;
        }

        webSocketClient = new LobbyWebSocketClient(serverUri);
        webSocketClient.connect();
    }

    public static void disconnectWebSocket() {
        if (instance != null && instance.webSocketClient != null) {
            instance.webSocketClient.close();
            instance.webSocketClient = null;
        }
    }

    public boolean isConnected() {
        return webSocketClient != null && webSocketClient.isOpen();
    }

    // Send join lobby message
    public void sendJoinLobby(Long userId, int lobbyCode) {
        if (!isConnected()) {
            Log.e(TAG, "WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "join");
            json.put("userId", userId);
            json.put("lobbyCode", lobbyCode);

            webSocketClient.send(json.toString());
            Log.d(TAG, "Sent join request: " + json.toString());
        } catch (JSONException e) {
            Log.e(TAG, "Error creating join message", e);
        }
    }

    // Send leave lobby message
    public void sendLeaveLobby(Long userId) {
        if (!isConnected()) {
            Log.e(TAG, "WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "leave");
            json.put("userId", userId);

            webSocketClient.send(json.toString());
            Log.d(TAG, "Sent leave request");
        } catch (JSONException e) {
            Log.e(TAG, "Error creating leave message", e);
        }
    }

    // Send ready status
    public void sendReadyStatus(Long userId, boolean ready) {
        if (!isConnected()) {
            Log.e(TAG, "WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "ready");
            json.put("userId", userId);
            json.put("ready", ready);

            webSocketClient.send(json.toString());
            Log.d(TAG, "Sent ready status: " + ready);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating ready message", e);
        }
    }

    // Send start game (owner only)
    public void sendStartGame(int lobbyCode) {
        if (!isConnected()) {
            Log.e(TAG, "WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "start");
            json.put("lobbyCode", lobbyCode);

            webSocketClient.send(json.toString());
            Log.d(TAG, "Sent start game request");
        } catch (JSONException e) {
            Log.e(TAG, "Error creating start message", e);
        }
    }

    // Send character selection
    public void sendCharacterSelection(Long userId, String character) {
        if (!isConnected()) {
            Log.e(TAG, "WebSocket not connected");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("action", "select_character");
            json.put("userId", userId);
            json.put("character", character);

            webSocketClient.send(json.toString());
            Log.d(TAG, "Sent character selection: " + character);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating character selection message", e);
        }
    }

    // Inner WebSocket Client class
    public class LobbyWebSocketClient extends WebSocketClient {
        public LobbyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d(TAG, "WebSocket opened");
            if (listener != null) {
                listener.onWebSocketOpen(handshakedata);
            }
        }

        @Override
        public void onMessage(String message) {
            Log.d(TAG, "WebSocket message received: " + message);
            if (listener != null) {
                listener.onWebSocketMessage(message);
            }
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d(TAG, "WebSocket closed: " + reason);
            if (listener != null) {
                listener.onWebSocketClose(code, reason, remote);
            }
        }

        @Override
        public void onError(Exception ex) {
            Log.e(TAG, "WebSocket error", ex);
            if (listener != null) {
                listener.onWebSocketError(ex);
            }
        }
    }
}