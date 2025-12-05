package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.graphics.PointF;
import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;

public class SendPlayerInfo implements GameWebSocketListener {

    private static final String TAG = "GAME";
    private float x;
    private float y;
    private Coordinates coordinates;
    private GameWebSocketManager.GameWebSocketClient gameWebSocketClient; //Reference to your WebSocket client

    //Game session info
    private Long userId;
    private Long gameId;

    public SendPlayerInfo(GameWebSocketManager.GameWebSocketClient gameWebSocketClient, Long userId, Long gameId) {
        //this.coordinates = new Coordinates();
        this.gameWebSocketClient =gameWebSocketClient;
        this.userId = userId;
        this.gameId = gameId;
    }

    /**
     * Processes player position and sends movement update to backend
     */
    public void sendableInfo(float x, float y, int faceDir) {

        // Convert negative coordinates to positive if needed
        float positiveX = Math.abs(x);
        float positiveY = Math.abs(y);

        System.out.println("Sending position: " + positiveX + ", " + positiveY);

        // Send movement update via WebSocket
        //GameWebSocketManager.getInstance().sendMovementUpdate(userId, gameId, positiveX, positiveY, faceDir);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocket connection opened");
    }

    @Override
    public void onWebSocketMessage(String message) throws JSONException {
        System.out.println("Received message: " + message);
        // Handle incoming messages from server (e.g., other players' positions)
        JSONObject json = new JSONObject(message);
        String type = json.getString("type");

        switch(type){
            case "tick_update":
                System.out.println("recieving info");
                updatePlayerPositions(json);
                break;
            case "attack":
                handleAttack();
                break;
            case "game_started":
                Log.d(TAG, "Game has started");
                break;
        }
    }


    private void handleAttack() {
    }

    private void updatePlayerPositions(JSONObject json) {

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