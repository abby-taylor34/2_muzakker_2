
package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.util.Log;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;
import org.json.JSONArray;

import java.util.HashMap;
import java.util.Map;

public class ReceivePlayersInfo implements GameWebSocketListener {

    private static final String TAG = "ReceivePlayersInfo";
    private Long currentUserId;
    private Map<Long, OtherPlayerData> otherPlayersData;

    // Callback interface to notify GamePanel of updates
    public interface PlayerUpdateCallback {
        void onPlayerPositionUpdate(Long userId, float x, float y, int direction);
        void onPlayerJoined(Long userId, String username);
        void onPlayerLeft(Long userId);
        void onGameStarted();
        void onGameEnded(String winnerId, JSONArray finalScores);
        void onTickUpdate(JSONArray players);
        void onMonsterKilled(Long playerId, String monsterId, int xp);
        void onMonsterDamaged(Long playerId, String monsterId, int damage, int health);
        void onChestOpened(Long playerId, String chestId, int xp, boolean mainChest);
    }

    private PlayerUpdateCallback callback;

    // Inner class to store player data
    public static class OtherPlayerData {
        public float x;
        public float y;
        public int direction;
        public String username;
        public int hp;
        public int xp;
        public boolean alive;

        public OtherPlayerData(float x, float y, int direction, String username) {
            this.x = x;
            this.y = y;
            this.direction = direction;
            this.username = username;
            this.hp = 100;
            this.xp = 0;
            this.alive = true;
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
        Log.d(TAG, "WebSocket opened - ready to receive game updates");
    }

    @Override
    public void onWebSocketMessage(String message) {
        try {
            JSONObject jsonMessage = new JSONObject(message);
            String messageType = jsonMessage.optString("type", "");

            Log.d(TAG, "Received message type: " + messageType);

            switch (messageType) {
                case "MOVEMENT_UPDATE":
                    handleMovementUpdate(jsonMessage);
                    break;

                case "game_started":
                    handleGameStarted();
                    break;

                case "game_ended":
                    handleGameEnded(jsonMessage);
                    break;

                case "tick_update":
                    handleTickUpdate(jsonMessage);
                    break;

                case "monster_killed":
                    handleMonsterKilled(jsonMessage);
                    break;

                case "monster_damaged":
                    handleMonsterDamaged(jsonMessage);
                    break;

                case "chest_opened":
                    handleChestOpened(jsonMessage);
                    break;

                case "player_moved":
                    handleMovementUpdate(jsonMessage);
                    break;

                default:
                    Log.w(TAG, "Unknown message type: " + messageType);
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing WebSocket message", e);
        }
    }

    /**
     * Handle movement updates from other players
     */
    private void handleMovementUpdate(JSONObject message) {
        try {
            Long userId = message.getLong("playerId");

            // Don't process our own movement updates
            if (userId.equals(currentUserId)) {
                return;
            }

            JSONObject position = message.getJSONObject("position");
            float x = (float) position.getDouble("x");
            float y = (float) position.getDouble("y");
            int direction = message.getInt("direction");

            //Update player data
            OtherPlayerData playerData = otherPlayersData.get(userId);
           //System.out.println(otherPlayersData.get(userId));
            if (playerData != null) {
                playerData.x = x;
                playerData.y = y;
                playerData.direction = direction;
            } else {
                //Create new player data if doesn't exist
                String username = message.optString("username", "Player" + userId);
                playerData = new OtherPlayerData(x, y, direction, username);
                if (callback != null) {
                    callback.onPlayerJoined(userId, username);
                }
                Log.d(TAG, "New player joined: " + username + " (ID: " + userId + ")");
                otherPlayersData.put(userId, playerData);
            }

            //Notify callback
            Log.d(TAG, callback.toString());
            if (callback != null) {
                callback.onPlayerPositionUpdate(userId, x, y, direction);
                Log.d(TAG, "callback is working");
            }

            Log.d(TAG, "Player " + userId + " moved to: (" + x + ", " + y + ")");

        } catch (Exception e) {
            Log.e(TAG, "Error handling movement update", e);
        }
    }

    /**
     * Handle game started event
     */
    private void handleGameStarted() {
        Log.d(TAG, "Game has started!");
        if (callback != null) {
            callback.onGameStarted();
        }
    }

    /**
     * Handle game ended event
     */
    private void handleGameEnded(JSONObject message) {
        try {
            String winnerId = message.optString("winnerId", null);
            JSONArray finalScores = message.optJSONArray("finalScores");

            Log.d(TAG, "Game ended. Winner: " + winnerId);

            if (callback != null) {
                callback.onGameEnded(winnerId, finalScores);
            }

            // Clear player data
            otherPlayersData.clear();

        } catch (Exception e) {
            Log.e(TAG, "Error handling game ended", e);
        }
    }

    /**
     * Handle tick updates with all player positions
     */
    private void handleTickUpdate(JSONObject message) {
        try {
            int tick = message.getInt("tick");
            JSONArray players = message.getJSONArray("players");

            // Update all players' data
            for (int i = 0; i < players.length(); i++) {
                JSONObject playerObj = players.getJSONObject(i);
                Long userId = playerObj.getLong("id");

                // Skip current user
                if (userId.equals(currentUserId)) {
                    continue;
                }

                String username = playerObj.getString("username");
                JSONObject position = playerObj.getJSONObject("position");
                float x = (float) position.getDouble("x");
                float y = (float) position.getDouble("y");
                int hp = playerObj.getInt("hp");
                int xp = playerObj.getInt("xp");
                boolean alive = playerObj.getBoolean("alive");

                OtherPlayerData playerData = otherPlayersData.get(userId);
                if (playerData == null) {
                    playerData = new OtherPlayerData(x, y, 0, username);
                    otherPlayersData.put(userId, playerData);
                }

                playerData.x = x;
                playerData.y = y;
                playerData.hp = hp;
                playerData.xp = xp;
                playerData.alive = alive;
            }

            // Notify callback
            if (callback != null) {
                callback.onTickUpdate(players);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling tick update", e);
        }
    }

    /**
     * Handle monster killed event
     */
    private void handleMonsterKilled(JSONObject message) {
        try {
            Long playerId = message.getLong("playerId");
            String monsterId = message.getString("monsterId");
            int xp = message.getInt("xp");

            Log.d(TAG, "Player " + playerId + " killed monster " + monsterId + " for " + xp + " XP");

            // Update player XP if it's another player
            if (!playerId.equals(currentUserId)) {
                OtherPlayerData playerData = otherPlayersData.get(playerId);
                if (playerData != null) {
                    playerData.xp += xp;
                }
            }

            if (callback != null) {
                callback.onMonsterKilled(playerId, monsterId, xp);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling monster killed", e);
        }
    }

    /**
     * Handle monster damaged event
     */
    private void handleMonsterDamaged(JSONObject message) {
        try {
            Long playerId = message.getLong("playerId");
            String monsterId = message.getString("monsterId");
            int damage = message.getInt("damage");
            int health = message.getInt("health");

            Log.d(TAG, "Player " + playerId + " damaged monster " + monsterId);

            if (callback != null) {
                callback.onMonsterDamaged(playerId, monsterId, damage, health);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling monster damaged", e);
        }
    }

    /**
     * Handle chest opened event
     */
    private void handleChestOpened(JSONObject message) {
        try {
            Long playerId = message.getLong("playerId");
            String chestId = message.getString("chestId");
            int xp = message.getInt("xp");
            boolean mainChest = message.getBoolean("mainChest");

            Log.d(TAG, "Player " + playerId + " opened chest " + chestId + " (" +
                    (mainChest ? "MAIN" : "regular") + ") for " + xp + " XP");

            // Update player XP if it's another player
            if (!playerId.equals(currentUserId)) {
                OtherPlayerData playerData = otherPlayersData.get(playerId);
                if (playerData != null) {
                    playerData.xp += xp;
                }
            }

            if (callback != null) {
                callback.onChestOpened(playerId, chestId, xp, mainChest);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling chest opened", e);
        }
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.d(TAG, "WebSocket closed: " + reason);
        otherPlayersData.clear();
    }

    @Override
    public void onWebSocketError(Exception ex) {
        Log.e(TAG, "WebSocket error", ex);
    }

    /**
     * Clean up resources
     */
    public void cleanup() {
        otherPlayersData.clear();
        callback = null;
    }
}