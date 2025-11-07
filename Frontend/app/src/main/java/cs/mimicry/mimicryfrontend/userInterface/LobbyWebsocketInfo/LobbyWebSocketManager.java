package cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;

public class LobbyWebSocketManager{

    private static LobbyWebSocketManager instance;
    private static LobbyWebSocketClient webSocketClient;
    private LobbyWebsocketListener webSocketListener;

    /**
     * Retrieves a synchronized instance of the WebSocketManager, ensuring that
     * only one instance of the WebSocketManager exists throughout the application.
     * Synchronization ensures thread safety when accessing or creating the instance.
     *
     * @return A synchronized instance of WebSocketManager.
     */
    public static synchronized LobbyWebSocketManager getInstance() {
        if (instance == null) {
            instance = new LobbyWebSocketManager();
        }
        return instance;
    }

    /**
     * Sets the WebSocketListener for this WebSocketManager instance. The WebSocketListener
     * is responsible for handling WebSocket events, such as received messages and errors.
     *
     * @param listener The WebSocketListener to be set for this WebSocketManager.
     */
    public void setWebSocketListener(LobbyWebsocketListener listener) {
        this.webSocketListener = listener;
    }

    /**
     * Connects to the WebSocket server at the specified URI.
     *
     * @param serverUri The URI of the WebSocket server.
     */
    public void connectWebSocket(URI serverUri) {
        if (webSocketClient == null || webSocketClient.isClosed()) {
            webSocketClient = new LobbyWebSocketClient(serverUri);
            webSocketClient.connect();
        }
    }

    /**
     * Sends a join lobby message to the WebSocket server.
     *
     * @param userId The ID of the user joining the lobby.
     * @param lobbyCode The code of the lobby to join.
     */
    public void sendJoinLobby(Long userId, int lobbyCode) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "join");
            message.put("userId", userId);
            message.put("lobbyCode", lobbyCode);

            sendMessage(message.toString());
        } catch (JSONException e) {
            Log.e("WebSocketManager", "Error creating join message", e);
        }
    }

    /**
     * Sends a leave lobby message to the WebSocket server.
     *
     * @param userId The ID of the user leaving the lobby.
     */
    public void sendLeaveLobby(Long userId) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "leave");
            message.put("userId", userId);

            sendMessage(message.toString());
        } catch (JSONException e) {
            Log.e("WebSocketManager", "Error creating leave message", e);
        }
    }

    /**
     * Sends a ready status message to the WebSocket server.
     *
     * @param userId The ID of the user.
     * @param ready Whether the user is ready or not.
     */
    public void sendReady(Long userId, boolean ready) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "ready");
            message.put("userId", userId);
            message.put("ready", ready);

            sendMessage(message.toString());
        } catch (JSONException e) {
            Log.e("WebSocketManager", "Error creating ready message", e);
        }
    }

    /**
     * Sends a start game message to the WebSocket server.
     *
     * @param userId The ID of the lobby owner starting the game.
     */
    public void sendStartGame(Long userId) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "start");
            message.put("userId", userId);

            sendMessage(message.toString());
        } catch (JSONException e) {
            Log.e("WebSocketManager", "Error creating start message", e);
        }
    }

    /**
     * Sends a character selection message to the WebSocket server.
     *
     * @param userId The ID of the user.
     * @param character The selected character.
     */
    public void sendCharacterSelection(Long userId, String character) {
        try {
            JSONObject message = new JSONObject();
            message.put("action", "character");
            message.put("userId", userId);
            message.put("character", character);

            sendMessage(message.toString());
        } catch (JSONException e) {
            Log.e("WebSocketManager", "Error creating character message", e);
        }
    }

    /**
     * Sends a WebSocket message to the connected WebSocket server.
     *
     * @param message The message to be sent to the WebSocket server.
     */
    private void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
            Log.d("WebSocketManager", "Sent message: " + message);
        } else {
            Log.e("WebSocketManager", "WebSocket is not connected");
        }
    }

    /**
     * Disconnects the WebSocket connection, terminating the communication with the
     * WebSocket server.
     */
    public static void disconnectWebSocket() {
        if (webSocketClient != null && !webSocketClient.isClosed()) {
            webSocketClient.close();
            webSocketClient = null;
        }
    }

    /**
     * Checks if the WebSocket is currently connected.
     *
     * @return true if connected, false otherwise.
     */
    public boolean isConnected() {
        return webSocketClient != null && webSocketClient.isOpen();
    }


    public class LobbyWebSocketClient extends WebSocketClient {

        private LobbyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        /**
         * Called when the WebSocket connection is successfully opened and a handshake
         * with the server has been completed.
         */
        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d("WebSocket", "Connected to lobby server");
            if (webSocketListener != null) {
                webSocketListener.onWebSocketOpen(handshakedata);
            }
        }

        /**
         * Called when a WebSocket message is received from the server.
         */
        @Override
        public void onMessage(String message) {
            Log.d("WebSocket", "Received message: " + message);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketMessage(message);
            }
        }

        /**
         * Called when the WebSocket connection is closed.
         */
        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d("WebSocket", "Connection closed: " + reason);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketClose(code, reason, remote);
            }
        }

        /**
         * Called when an error occurs during WebSocket communication.
         */
        @Override
        public void onError(Exception ex) {
            Log.e("WebSocket", "WebSocket error", ex);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(ex);
            }
        }
    }
}
