package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.graphics.PointF;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;

public class SendPlayerInfo implements GameWebSocketListener {

    private float x;
    private float y;
    private Coordinates coordinates;
    private GameWebSocketManager.GameWebSocketClient gameWebSocketClient; // Reference to your WebSocket client

    // Game session info
    private Long userId;
    private Long gameId;

    public SendPlayerInfo(GameWebSocketManager.GameWebSocketClient gameWebSocketClient, Long userId, Long gameId) {
        this.coordinates = new Coordinates();
        this.gameWebSocketClient =gameWebSocketClient;
        this.userId = userId;
        this.gameId = gameId;
    }

    /**
     * Processes player position and sends movement update to backend
     */
    public PointF receivedSendableInfo(float cameraX, float cameraY, int faceDir) {
        x = coordinates.getCoordX(cameraX);
        y = coordinates.getCoordY(cameraY);

        // Convert negative coordinates to positive if needed
        float positiveX = Math.abs(x);
        float positiveY = Math.abs(y);

        System.out.println("Sending position: " + positiveX + ", " + positiveY);

        // Send movement update via WebSocket
        sendMovementUpdate(positiveX, positiveY, faceDir);

        PointF pos = new PointF(positiveX, positiveY);
        return pos;
    }

    /**
     * Creates and sends a MovementRequest to the backend
     */
    private void sendMovementUpdate(float x, float y, int direction) {
        try {
            JSONObject movementRequest = new JSONObject();
            movementRequest.put("userId", userId);
            movementRequest.put("gameId", gameId);

            // Create position object
            JSONObject position = new JSONObject();
            position.put("x", x);
            position.put("y", y);
            movementRequest.put("position", position);

            movementRequest.put("direction", direction);

            // Send via WebSocket
            if (gameWebSocketClient != null && gameWebSocketClient.isOpen()) {
                gameWebSocketClient.send(movementRequest.toString());
            }
        } catch (Exception e) {
            System.err.println("Error sending movement update: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocket connection opened");
    }

    @Override
    public void onWebSocketMessage(String message) {
        System.out.println("Received message: " + message);
        // Handle incoming messages from server (e.g., other players' positions)
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        System.out.println("WebSocket closed: " + reason);
    }

    @Override
    public void onWebSocketError(Exception ex) {
        System.err.println("WebSocket error: " + ex.getMessage());
        ex.printStackTrace();
    }
}