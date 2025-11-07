package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager.LobbyWebSocketClient;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.WaitingRoom.LobbyWaitingRoomActivity;

public class CreateLobbyActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "CreateLobbyActivity"; //Tag for logging
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby"; //Websocket url for server
    //private static final String WS_URL = "ws://10.0.2.2:8080/ws/app/lobby/join";

    private Button createPublicLobby;
    private Button createPrivateLobby;
    private Button deleteLobby;
    private Button createLobbyBackButton;
    private User user;
    private LobbyInfo currentLobby; // Store the current lobby information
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

        LobbyWebSocketManager.getInstance().setWebSocketListener(CreateLobbyActivity.this);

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
            LobbyWebSocketManager.disconnectWebSocket();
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
                        handleLobbyCreated(response, true);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing lobby response", e);
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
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
        System.out.println(user.getId());
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/public?ownerId=" + (long)user.getId() + "&name=" + user.getUsername();// + "&name=" + user.getUsername();
        System.out.println(url);
        JSONObject jsonLobby = new JSONObject();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonLobby,
                response -> {
                    //System.out.println("i'm working");
                    try {
                        handleLobbyCreated(response, false); //is not private
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing lobby response", e);
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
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
    /**
     * Handle successful lobby creation and initiate WebSocket connection
     */
    private void handleLobbyCreated(JSONObject response, boolean isPrivate) throws JSONException, URISyntaxException {
        // Create LobbyInfo object from the response
        currentLobby = new LobbyInfo();
        currentLobby.setId(response.getLong("id"));
        currentLobby.setLobbyCode(response.getInt("lobbyCode"));
        System.out.println(response.getInt("lobbyCode"));
        currentLobby.setName(response.optString("name", "Lobby " + currentLobby.getLobbyCode()));
        currentLobby.setOwnerId((long)user.getId());
        currentLobby.setPrivate(isPrivate);

        // Set additional fields if they exist in the response
        if (response.has("maxPlayers")) {
            currentLobby.setMaxPlayers(response.getInt("maxPlayers"));
        }
        if (response.has("status")) {
            currentLobby.setStatus(response.getString("status"));
        }

        Log.d(TAG, "Lobby created - ID: " + currentLobby.getId() + ", Code: " + currentLobby.getLobbyCode());

        // Connect to WebSocket
        URI serverUri = new URI(WS_URL);
        LobbyWebSocketManager.getInstance().connectWebSocket(serverUri);



        Toast.makeText(this, "Lobby created: " + currentLobby.getName() +
                        " (Code: " + currentLobby.getLobbyCode() + ")",
                Toast.LENGTH_LONG).show();
    }



    void deleteLobby() {
        if (currentLobby == null) {
            Toast.makeText(this, "No lobby to delete", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/" + currentLobby.getId() + "?ownerId=" + currentLobby.getOwnerId();
        //String url = "http://localhost:8080/lobbies/" + user.getId();

        StringRequest deleteReq = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Lobby deleted", Toast.LENGTH_SHORT).show();
                    LobbyWebSocketManager.disconnectWebSocket();
                    lobbyId = null;
                    lobbyCode = null;
                },
                error -> Toast.makeText(this, "Error deleting lobby", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LobbyWebSocketManager.disconnectWebSocket();
    }


    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected");
            Toast.makeText(this, "Connected to lobby", Toast.LENGTH_SHORT).show();

            // Automatically join the lobby after connection
            //System.out.println("current lobby" + currentLobby);
            //System.out.println("lobbyID" + currentLobby.getId());
            if (currentLobby != null && currentLobby.getLobbyCode() != null) {
                LobbyWebSocketManager.getInstance().sendJoinLobby( //Might need to switch this to the intent swap
                        (long)user.getId(),
                        currentLobby.getLobbyCode()
                );

                System.out.println("Successfully joined lobby!");
                Intent intent = new Intent(this, LobbyWaitingRoomActivity.class);
                intent.putExtra("user", user);
                intent.putExtra("lobbyInfo", currentLobby);
                startActivity(intent);

            }
        });
    }


    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received WebSocket message: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");

                switch (type) {
                    case "join_success":
                        handleJoinSuccess(json);
                        break;
                    case "lobby_state":
                        handleLobbyState(json);
                        break;
                    case "player_ready":
                        handlePlayerReady(json);
                        break;
                    case "all_players_ready":
                        handleAllPlayersReady();
                        break;
                    case "character_changed":
                        handleCharacterChanged(json);
                        break;
                    case "owner_changed":
                        handleOwnerChanged(json);
                        break;
                    case "lobby_deleted":
                        handleLobbyDeleted();
                        break;
                    case "error":
                        handleError(json);
                        break;
                    case "start_success":
                        handleGameStart();
                        break;
                    default:
                        Log.w(TAG, "Unknown message type: " + type);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing WebSocket message", e);
            }
        });
    }

    private void handleJoinSuccess(JSONObject json) throws JSONException {
        System.out.println(json);
        System.out.println("hello there guys");

        // Navigate to the lobby room activity
        if (json != null) {
            Toast.makeText(this, "Successfully joined lo,bby!", Toast.LENGTH_SHORT).show();
            System.out.println("Successfully joined lobby!");
            Intent intent = new Intent(this, LobbyWaitingRoomActivity.class);
            intent.putExtra("user", user);
            intent.putExtra("lobbyInfo", currentLobby);
            startActivity(intent);
        }
    }

    private void handleLobbyState(JSONObject json) throws JSONException {
        // Update lobby info with current state
        if (currentLobby != null) {
            currentLobby.setCurrentPlayers(json.getInt("playerCount"));
            currentLobby.setMaxPlayers(json.getInt("maxPlayers"));
            currentLobby.setStatus(json.getString("status"));
        }

        int playerCount = json.getInt("playerCount");
        int maxPlayers = json.getInt("maxPlayers");
        String status = json.getString("status");

        Log.d(TAG, "Lobby state - Players: " + playerCount + "/" + maxPlayers + ", Status: " + status);
    }

    private void handlePlayerReady(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        boolean ready = json.getBoolean("ready");
        Log.d(TAG, "Player " + userId + " ready status: " + ready);
    }

    private void handleAllPlayersReady() {
        Toast.makeText(this, "All players are ready!", Toast.LENGTH_SHORT).show();
    }

    private void handleCharacterChanged(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String character = json.getString("character");
        Log.d(TAG, "Player " + userId + " selected character: " + character);
    }

    private void handleOwnerChanged(JSONObject json) throws JSONException {
        Long newOwnerId = json.getLong("newOwnerId");
        String newOwnerName = json.getString("newOwnerName");

        if (currentLobby != null) {
            currentLobby.setOwnerId(newOwnerId);
        }

        Toast.makeText(this, newOwnerName + " is now the lobby owner", Toast.LENGTH_SHORT).show();
    }

    private void handleLobbyDeleted() {
        Toast.makeText(this, "Lobby was deleted", Toast.LENGTH_SHORT).show();
        LobbyWebSocketManager.disconnectWebSocket();
        currentLobby = null;
        finish();
    }

    private void handleError(JSONObject json) throws JSONException {
        String errorMessage = json.getString("message");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "Server error: " + errorMessage);
    }

    private void handleGameStart() {
        Toast.makeText(this, "Game is starting!", Toast.LENGTH_SHORT).show();
        // TODO: Navigate to game activity
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            String closedBy = remote ? "server" : "local";
            Log.d(TAG, "WebSocket closed by " + closedBy + ": " + reason);
            Toast.makeText(this, "Disconnected from lobby", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            Log.e(TAG, "WebSocket error", ex);
            Toast.makeText(this, "Connection error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}