package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.graphics.PointF;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;
import org.json.JSONArray;

import java.util.HashMap;
import java.util.Map;

import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;

public class ReceivePlayersInfo implements WebSocketListener {

    private Long currentUserId;
    private Map<Long, OtherPlayerData> otherPlayersData;

    // Callback interface to notify GamePanel of updates
    public interface PlayerUpdateCallback {
        void onPlayerPositionUpdate(Long userId, float x, float y, int direction);
        void onPlayerJoined(Long userId, String characterDecal);
        void onPlayerLeft(Long userId);
    }

    private PlayerUpdateCallback callback;

    // Inner class to store player data before creating character objects
    public static class OtherPlayerData {
        public float x;
        public float y;
        public int direction;
        public String characterDecal;

        public OtherPlayerData(float x, float y, int direction, String characterDecal) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.characterDecal = characterDecal;
        }
    }

    public ReceivePlayersInfo(Long currentUserId, PlayerUpdateCallback callback) {
        this.currentUserId = currentUserId;
        this.otherPlayersData = new HashMap<>();
        this.callback = callback;
    }

    /**
     * Get data for a specific player
     */
    public OtherPlayerData getPlayerData(Long userId) {
        return otherPlayersData.get(userId);
    }

    /**
     * Get all other players' data
     */
    public Map<Long, OtherPlayerData> getAllPlayersData() {
        return otherPlayersData;
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocket opened - ready to receive player updates");
    }

    @Override
    public void onWebSocketMessage(String message) {
        try {
            JSONObject jsonMessage = new JSONObject(message);
            String messageType = jsonMessage.optString("type", "");

            switch (messageType) {
                case "MOVEMENT_UPDATE":
                    handleMovementUpdate(jsonMessage);
                    break;

                case "PLAYER_JOINED":
                    handlePlayerJoined(jsonMessage);
                    break;

                case "PLAYER_LEFT":
                    handlePlayerLeft(jsonMessage);
                    break;

                case "GAME_STATE":
                    handleGameState(jsonMessage);
                    break;

                default:
                    System.out.println("Unknown message type: " + messageType);
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error parsing WebSocket message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle movement updates from other players
     */
    private void handleMovementUpdate(JSONObject message) {
        try {
            Long userId = message.getLong("userId");

            // Don't process our own movement updates
            if (userId.equals(currentUserId)) {
                return;
            }

            JSONObject position = message.getJSONObject("position");
            float x = (float) position.getDouble("x");
            float y = (float) position.getDouble("y");
            int direction = message.getInt("direction");

            // Update player data
            OtherPlayerData playerData = otherPlayersData.get(userId);
            if (playerData != null) {
                playerData.x = x;
                playerData.y = y;
                playerData.direction = direction;
            } else {
                // Create new player data if doesn't exist
                String decal = message.optString("characterDecal", "default");
                playerData = new OtherPlayerData(x, y, direction, decal);
                otherPlayersData.put(userId, playerData);
            }

            // Notify callback
            if (callback != null) {
                callback.onPlayerPositionUpdate(userId, x, y, direction);
            }

            System.out.println("Player " + userId + " moved to: (" + x + ", " + y + ")");

        } catch (Exception e) {
            System.err.println("Error handling movement update: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle new player joining the game
     */
    private void handlePlayerJoined(JSONObject message) {
        try {
            Long userId = message.getLong("userId");

            // Don't add ourselves
            if (userId.equals(currentUserId)) {
                return;
            }

            String characterDecal = message.optString("characterDecal", "default");

            float x = 0, y = 0;
            int direction = 0;

            if (message.has("position")) {
                JSONObject position = message.getJSONObject("position");
                x = (float) position.getDouble("x");
                y = (float) position.getDouble("y");
            }

            if (message.has("direction")) {
                direction = message.getInt("direction");
            }

            // Store player data
            OtherPlayerData playerData = new OtherPlayerData(x, y, direction, characterDecal);
            otherPlayersData.put(userId, playerData);

            // Notify callback
            if (callback != null) {
                callback.onPlayerJoined(userId, characterDecal);
            }

            System.out.println("Player " + userId + " joined with character: " + characterDecal);

        } catch (Exception e) {
            System.err.println("Error handling player joined: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle player leaving the game
     */
    private void handlePlayerLeft(JSONObject message) {
        try {
            Long userId = message.getLong("userId");

            // Remove player data
            otherPlayersData.remove(userId);

            // Notify callback
            if (callback != null) {
                callback.onPlayerLeft(userId);
            }

            System.out.println("Player " + userId + " left the game");

        } catch (Exception e) {
            System.err.println("Error handling player left: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle initial game state with all current players
     */
    private void handleGameState(JSONObject message) {
        try {
            JSONArray players = message.getJSONArray("players");

            for (int i = 0; i < players.length(); i++) {
                JSONObject playerData = players.getJSONObject(i);
                Long userId = playerData.getLong("userId");

                // Skip current user
                if (userId.equals(currentUserId)) {
                    continue;
                }

                String characterDecal = playerData.optString("characterDecal", "default");
                float x = 0, y = 0;
                int direction = 0;

                if (playerData.has("position")) {
                    JSONObject position = playerData.getJSONObject("position");
                    x = (float) position.getDouble("x");
                    y = (float) position.getDouble("y");
                }

                if (playerData.has("direction")) {
                    direction = playerData.getInt("direction");
                }

                // Store player data
                OtherPlayerData data = new OtherPlayerData(x, y, direction, characterDecal);
                otherPlayersData.put(userId, data);

                // Notify callback
                if (callback != null) {
                    callback.onPlayerJoined(userId, characterDecal);
                }

                System.out.println("Loaded player " + userId + " at (" + x + ", " + y + ")");
            }

        } catch (Exception e) {
            System.err.println("Error handling game state: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        System.out.println("WebSocket closed: " + reason);
        otherPlayersData.clear();
    }

    @Override
    public void onWebSocketError(Exception ex) {
        System.err.println("WebSocket error: " + ex.getMessage());
        ex.printStackTrace();
    }

    /**
     * Clean up resources
     */
    public void cleanup() {
        otherPlayersData.clear();
        callback = null;
    }
}