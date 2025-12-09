package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.util.Log;

/**
 * Simplified class for sending player position updates to the backend.
 * Most message handling is now done in ReceivePlayersInfo.
 */
public class SendPlayerInfo {

    private static final String TAG = "SendPlayerInfo";
    private Long userId;
    private Long gameId;

    public SendPlayerInfo(Long userId, Long gameId) {
        this.userId = userId;
        this.gameId = gameId;
    }

    /**
     * Processes player position and sends movement update to backend
     */
    public void sendPlayerPosition(float x, float y, int faceDir) {
        // Convert negative coordinates to positive if needed
        float positiveX = Math.abs(x);
        float positiveY = Math.abs(y);

        Log.d(TAG, "Sending position: (" + positiveX + ", " + positiveY + ") direction: " + faceDir);

        // Send movement update via WebSocket
        GameWebSocketManager.getInstance().sendMovementUpdate(
                userId,
                gameId,
                positiveX,
                positiveY,
                faceDir
        );
    }

    /**
     * Sends an attack action to the backend
     */
    public void sendAttack(String monsterId) {
        // You can implement this when you add attack functionality
        Log.d(TAG, "Sending attack on monster: " + monsterId);
    }

    /**
     * Sends a chest open action to the backend
     */
    public void sendChestOpen(String chestId) {
        // You can implement this when you add chest functionality
        Log.d(TAG, "Sending chest open: " + chestId);
    }
}