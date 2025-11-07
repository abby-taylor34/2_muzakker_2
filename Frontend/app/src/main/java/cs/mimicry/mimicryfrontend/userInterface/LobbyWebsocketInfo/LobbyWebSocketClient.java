package cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo;


import com.google.gson.Gson;
import android.util.Log;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class LobbyWebSocketClient extends WebSocketClient {
    private static final String TAG = "LobbyWebSocket";
    private final Gson gson = new Gson();
    private LobbyWebSocketListener listener;

    public interface LobbyWebSocketListener {
        void onLobbyStateUpdate(Map<String, Object> state);
        void onLobbyEvent(Map<String, Object> event);
        void onError(String code, String message);
        void onConnectionEstablished();
    }

    public LobbyWebSocketClient(URI serverUri, LobbyWebSocketListener listener) {
        super(serverUri);
        this.listener = listener;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        Log.d(TAG, "WebSocket Connected");
        if (listener != null) {
            listener.onConnectionEstablished();
        }
    }

    @Override
    public void onMessage(String message) {
        Log.d(TAG, "Message received: " + message);
        try {
            Map<String, Object> data = gson.fromJson(message, Map.class);

            // Determine message type based on destination
            if (message.contains("\"type\":\"ERROR\"")) {
                String code = (String) data.get("code");
                String errorMsg = (String) data.get("message");
                if (listener != null) {
                    listener.onError(code, errorMsg);
                }
            } else if (data.containsKey("players")) {
                // This is a lobby state update
                if (listener != null) {
                    listener.onLobbyStateUpdate(data);
                }
            } else if (data.containsKey("type")) {
                // This is an event (READY_CHANGED, GAME_STARTED, etc.)
                if (listener != null) {
                    listener.onLobbyEvent(data);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing message", e);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        Log.d(TAG, "WebSocket Closed: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        Log.e(TAG, "WebSocket Error", ex);
    }

    /**
     * Send join lobby request
     */
    public void joinLobby(Long userId, Integer lobbyCode) {
        Map<String, Object> request = new HashMap<>();
        request.put("userId", userId);
        request.put("lobbyCode", lobbyCode);

        String message = createStompMessage("/app/lobby/join", request);
        send(message);
        Log.d(TAG, "Sent join lobby request");
    }

    /**
     * Send leave lobby request
     */
    public void leaveLobby(Long lobbyId, Long userId) {
        Map<String, Object> request = new HashMap<>();
        request.put("lobbyId", lobbyId);
        request.put("userId", userId);

        String message = createStompMessage("/app/lobby/leave", request);
        send(message);
        Log.d(TAG, "Sent leave lobby request");
    }

    /**
     * Toggle ready status
     */
    public void toggleReady(Long lobbyId, Long userId, boolean ready) {
        Map<String, Object> request = new HashMap<>();
        request.put("lobbyId", lobbyId);
        request.put("userId", userId);
        request.put("ready", ready);

        String message = createStompMessage("/app/lobby/ready", request);
        send(message);
        Log.d(TAG, "Sent ready toggle request");
    }

    /**
     * Start game (owner only)
     */
    public void startGame(Long lobbyId, Long userId) {
        Map<String, Object> request = new HashMap<>();
        request.put("lobbyId", lobbyId);
        request.put("userId", userId);

        String message = createStompMessage("/app/lobby/start", request);
        send(message);
        Log.d(TAG, "Sent start game request");
    }

    /**
     * Subscribe to lobby updates
     */
    public void subscribeLobby(Long lobbyId) {
        // Subscribe to state updates
        String stateSubscribe = createStompSubscribe("/topic/lobby/" + lobbyId + "/state", "sub-state-" + lobbyId);
        send(stateSubscribe);

        // Subscribe to events
        String eventSubscribe = createStompSubscribe("/topic/lobby/" + lobbyId + "/events", "sub-events-" + lobbyId);
        send(eventSubscribe);

        Log.d(TAG, "Subscribed to lobby " + lobbyId);
    }

    /**
     * Create STOMP SEND frame
     */
    //Recieves the payload as a mapped object and converts to
    private String createStompMessage(String destination, Map<String, Object> payload) {
        String json = gson.toJson(payload);
        return "SEND\n" +
                "destination:" + destination + "\n" +
                "content-type:application/json\n" +
                "\n" +
                json + "\0";
    }

    /**
     * Create STOMP SUBSCRIBE frame
     */
    private String createStompSubscribe(String destination, String id) {
        return "SUBSCRIBE\n" +
                "id:" + id + "\n" +
                "destination:" + destination + "\n" +
                "\n" +
                "\0";
    }

    /**
     * Create STOMP CONNECT frame
     */
    public void sendConnectFrame() {
        String connectFrame = "CONNECT\n" +
                "accept-version:1.1,1.2\n" +
                "heart-beat:10000,10000\n" +
                "\n" +
                "\0";
        send(connectFrame);
        Log.d(TAG, "Sent CONNECT frame");
    }
}