package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.Map;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.Lobby;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebSocketClient;

public class CreateLobbyActivity extends AppCompatActivity implements cs.mimicry.mimicryfrontend.userInterface.LobbyWebSocketClient.LobbyWebSocketListener {

    private static final String TAG = "CreateLobbyActivity"; //Tag for logging
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws"; //Websocket url for server
    //private static final String WS_URL = "ws://10.0.2.2:8080/ws/app/lobby/join";

    private Button createPublicLobby;
    private Button createPrivateLobby;
    private Button deleteLobby;
    private Button createLobbyBackButton;
    private User user;
    private Lobby lobby;
    private LobbyWebSocketClient webSocketClient;

    // Store lobby details after creation
    private Long lobbyId;
    private Integer lobbyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_lobby);

        Intent userIntent = getIntent();
        user = (User) userIntent.getParcelableExtra("startPageToCreateLobby");

        createPrivateLobby = findViewById(R.id.create_private_button);
        createPublicLobby = findViewById(R.id.create_public_button);
        createLobbyBackButton = findViewById(R.id.create_lobby_back_button);
        deleteLobby = findViewById(R.id.create_lobby_delete_button);

        createPrivateLobby.setOnClickListener(v -> {
            try {
                createPrivateLobby();
            } catch (JSONException e) {
                Log.e(TAG, "Error creating private lobby", e);
                Toast.makeText(this, "Error creating lobby", Toast.LENGTH_SHORT).show();
            }
        });

        createPublicLobby.setOnClickListener(v -> {
            try {
                createPublicLobby();
            } catch (JSONException e) {
                Log.e(TAG, "Error creating public lobby", e);
                Toast.makeText(this, "Error creating lobby", Toast.LENGTH_SHORT).show();
            }
        });

        deleteLobby.setOnClickListener(v -> deleteLobby());

        createLobbyBackButton.setOnClickListener(v -> {
            disconnectWebSocket();
            Intent intent = new Intent(CreateLobbyActivity.this, MainActivity.class);
            intent.putExtra("UserInfoToEdit", user);
            startActivity(intent);
        });
    }

    void createPrivateLobby() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/private/" + user.getId();
        JSONObject jsonLobby = new JSONObject();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonLobby,
                response -> {
                    try {
                        handleLobbyCreated(response);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing lobby response", e);
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String message;
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String responseBody = new String(error.networkResponse.data);
                        message = "HTTP " + statusCode + ": " + responseBody;
                        Log.e(TAG, "Server error: " + message);
                        Log.e(TAG, "User ID: " + user.getId());
                    } else {
                        message = error.toString();
                        Log.e(TAG, "Network error: " + message);
                    }
                    Toast.makeText(this, "Lobby Creation failed: " + message, Toast.LENGTH_LONG).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    void createPublicLobby() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/" + user.getId();
        JSONObject jsonLobby = new JSONObject();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonLobby,
                response -> {
                    try {
                        handleLobbyCreated(response);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing lobby response", e);
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String message;
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String responseBody = new String(error.networkResponse.data);
                        message = "HTTP " + statusCode + ": " + responseBody;
                        Log.e(TAG, "Server error: " + message);
                        Log.e(TAG, "User ID: " + user.getId());
                    } else {
                        message = error.toString();
                        Log.e(TAG, "Network error: " + message);
                    }
                    Toast.makeText(this, "Lobby Creation failed: " + message, Toast.LENGTH_LONG).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    /**
     * Handle successful lobby creation and initiate WebSocket connection
     */
    private void handleLobbyCreated(JSONObject response) throws JSONException {
        // Parse lobby details from response
        lobbyId = response.getLong("id");
        System.out.println(lobbyId);
        lobbyCode = response.getInt("lobbyCode");
        String lobbyName = response.optString("name", "Lobby " + lobbyCode);
        System.out.println(lobbyName);

        Toast.makeText(this, "Lobby created: " + lobbyName + " (Code: " + lobbyCode + ")",
                Toast.LENGTH_LONG).show();

        // Connect to WebSocket
        connectWebSocket();
    }

    /**
     * Establish WebSocket connection and join the lobby
     */
    private void connectWebSocket() {
        try {
            URI serverUri = new URI(WS_URL);
            webSocketClient = new LobbyWebSocketClient(serverUri, this);
            webSocketClient.connect();

            Log.d(TAG, "Connecting to WebSocket...");
            Toast.makeText(this, "Connecting to lobby...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error connecting to WebSocket", e);
            Toast.makeText(this, "Failed to connect to lobby", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Disconnect WebSocket when leaving
     */
    private void disconnectWebSocket() {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            if (lobbyId != null) {
                webSocketClient.leaveLobby(lobbyId, (long) user.getId());
            }
            webSocketClient.close();
            webSocketClient = null;
        }
    }

    void deleteLobby() {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/" + user.getId();
        //String url = "http://localhost:8080/lobbies/" + user.getId();

        StringRequest deleteReq = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Lobby deleted", Toast.LENGTH_SHORT).show();
                    disconnectWebSocket();
                    lobbyId = null;
                    lobbyCode = null;
                },
                error -> Toast.makeText(this, "Error deleting lobby", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);
    }

    //CALLBACKS
    @Override
    public void onConnectionEstablished() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Connected to lobby server", Toast.LENGTH_SHORT).show();

            // Send STOMP CONNECT frame
            webSocketClient.sendConnectFrame();

            // Wait a moment for STOMP connection, then subscribe and join
            new android.os.Handler().postDelayed(() -> {
                if (lobbyId != null && lobbyCode != null) {
                    // Subscribe to lobby updates
                    webSocketClient.subscribeLobby(lobbyId);

                    // Join the lobby
                    webSocketClient.joinLobby((long) user.getId(), lobbyCode);
                }
            }, 500);
        });
    }

    @Override
    public void onLobbyStateUpdate(Map<String, Object> state) {
        runOnUiThread(() -> {
            Log.d(TAG, "Lobby state update: " + state);

            // Update UI with lobby state
            // You can extract player list, ready states, etc.
            Object playersObj = state.get("currentPlayerCount");
            if (playersObj != null) {
                Double count = (Double) playersObj;
                Toast.makeText(this, "Players in lobby: " + count.intValue(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onLobbyEvent(Map<String, Object> event) {
        runOnUiThread(() -> {
            String eventType = (String) event.get("type");
            Log.d(TAG, "Lobby event: " + eventType);

            switch (eventType) {
                case "GAME_STARTED":
                    Double gameIdDouble = (Double) event.get("gameId");
                    Long gameId = gameIdDouble.longValue();
                    Toast.makeText(this, "Game starting! ID: " + gameId, Toast.LENGTH_LONG).show();
                    // Navigate to game activity
                    // startGameActivity(gameId);
                    break;

                case "READY_CHANGED":
                    // Handle player ready state changes
                    break;

                case "OWNER_CHANGED":
                    Toast.makeText(this, "Lobby owner changed", Toast.LENGTH_SHORT).show();
                    break;

                case "AUTO_START_READY":
                    Toast.makeText(this, "All players ready! Owner can start game",
                            Toast.LENGTH_SHORT).show();
                    break;

                case "LOBBY_DELETED":
                    Toast.makeText(this, "Lobby was deleted", Toast.LENGTH_SHORT).show();
                    finish();
                    break;
            }
        });
    }

    @Override
    public void onError(String code, String message) {
        runOnUiThread(() -> {
            Log.e(TAG, "WebSocket error: " + code + " - " + message);
            Toast.makeText(this, "Error: " + message, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        disconnectWebSocket();
    }
}