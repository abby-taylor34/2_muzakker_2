package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.WaitingRoom.LobbyWaitingRoomActivity;

public class publicLobbyActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "PublicLobbyActivity";
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby";
    private static final String LOBBIES_URL = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies";

    private Button go_to_private_lobby;
    private TextView testText;
    private LinearLayout linLay;
    private Button publicLobbyBackButton;

    private User user;
    private LobbyInfo joiningLobby; // Store the lobby being joined

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_public_lobby);

        linLay = findViewById(R.id.linLay);

        Intent userIntent = getIntent();
        user = (User) userIntent.getParcelableExtra("StartPageToPublicJoin");
        System.out.println(user.getUsername());

        go_to_private_lobby = findViewById(R.id.go_to_private_lobby_button);
        publicLobbyBackButton = findViewById(R.id.public_lobby_back_button);

        // Set this activity as the WebSocket listener
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);

        go_to_private_lobby.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(publicLobbyActivity.this, privateLobbyActivity.class);
                intent.putExtra("UserInfoToEdit", user);
                startActivity(intent);
            }
        });

        publicLobbyBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LobbyWebSocketManager.disconnectWebSocket();
                Intent intent = new Intent(publicLobbyActivity.this, MainActivity.class);
                intent.putExtra("UserInfoToEdit", user);
                startActivity(intent);
            }
        });

        loadPublicLobbies();
    }

    private void loadPublicLobbies() {
        JsonArrayRequest stringRequest = new JsonArrayRequest(Request.Method.GET, LOBBIES_URL + "/public", null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            for(int i = 0; i < response.length(); i++){
                                //System.out.println(response.length());
                                JSONObject lobby = response.getJSONObject(i);
                                int lobbyCode = lobby.getInt("lobbyCode");
                                int playerCount = lobby.getInt("playerCount");
                                boolean is_private = lobby.getBoolean("isPrivate");
                                //System.out.println(lobbyCode);

                                if(!is_private){
                                    createLobbyRow(lobby, lobbyCode, playerCount);
                                }
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "Error parsing lobbies", e);
                            Toast.makeText(publicLobbyActivity.this,
                                    "Error loading lobbies", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error fetching lobbies: " + error.getMessage());
                Toast.makeText(publicLobbyActivity.this,
                        "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void createLobbyRow(JSONObject lobbyJson, int lobbyCode, int playerCount) {
        LinearLayout row = new LinearLayout(getApplicationContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(5, 5, 5, 5);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        row.setLayoutParams(params);

        TextView lobbyNumberText = new TextView(getApplicationContext());
        lobbyNumberText.setText("Code: " + lobbyCode);
        lobbyNumberText.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView playerCountText = new TextView(getApplicationContext());
        playerCountText.setText("Players: " + playerCount + "/4");
        playerCountText.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button joinLobbyButton = new Button(getApplicationContext());
        joinLobbyButton.setText("Join!");
        joinLobbyButton.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        joinLobbyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                joinLobby(lobbyJson, lobbyCode);
            }
        });

        row.addView(lobbyNumberText);
        row.addView(playerCountText);
        row.addView(joinLobbyButton);

        linLay.addView(row);
    }

    private void joinLobby(JSONObject lobbyJson, int lobbyCode) {
        try {
            // Create LobbyInfo object from the JSON
            joiningLobby = new LobbyInfo();
            joiningLobby.setLobbyCode(lobbyCode);
            joiningLobby.setId(lobbyJson.getLong("id"));
            joiningLobby.setName(lobbyJson.optString("name", "Lobby " + lobbyCode));
            joiningLobby.setPrivate(false);
            joiningLobby.setCurrentPlayers(lobbyJson.getInt("playerCount"));
            joiningLobby.setMaxPlayers(lobbyJson.optInt("maxPlayers", 4));
            joiningLobby.setOwnerId(lobbyJson.getLong("ownerId"));
            joiningLobby.setStatus(lobbyJson.optString("status", "WAITING"));
            System.out.println(joiningLobby.getLobbyCode());

            Log.d(TAG, "Joining lobby - Code: " + lobbyCode + ", ID: " + joiningLobby.getId());

            // Connect to WebSocket
            URI serverUri = new URI(WS_URL);
            LobbyWebSocketManager.getInstance().connectWebSocket(serverUri);

            Toast.makeText(this, "Connecting to lobby...", Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing lobby info", e);
            Toast.makeText(this, "Error joining lobby", Toast.LENGTH_SHORT).show();
        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid WebSocket URI", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected");
            Toast.makeText(this, "Connected to server", Toast.LENGTH_SHORT).show();

            // Automatically send join message after connection
            if (joiningLobby != null && joiningLobby.getLobbyCode() != null) {
                LobbyWebSocketManager.getInstance().sendJoinLobby(
                        (long)user.getId(),
                        joiningLobby.getLobbyCode()
                );
            }
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received message: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");

                switch (type) {
                    case "join_success":
                        handleJoinSuccess(json);
                        break;
                    case "error":
                        handleError(json);
                        break;
                    default:
                        Log.d(TAG, "Received message type: " + type);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing message", e);
            }
        });
    }

    private void handleJoinSuccess(JSONObject json) throws JSONException {
        Toast.makeText(this, "Successfully joined lobby!", Toast.LENGTH_SHORT).show();
        System.out.println("I work");

        //Navigate to the waiting room activity
        Intent intent = new Intent(publicLobbyActivity.this, LobbyWaitingRoomActivity.class);
        intent.putExtra("user", user);
        intent.putExtra("lobbyInfo", joiningLobby);
        startActivity(intent);
    }

    private void handleError(JSONObject json) throws JSONException {
        String errorMessage = json.getString("message");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "Server error: " + errorMessage);

        // Disconnect on error
        LobbyWebSocketManager.disconnectWebSocket();
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket closed: " + reason);
        });
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            Log.e(TAG, "WebSocket error", ex);
            Toast.makeText(this, "Connection error: " + ex.getMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Only disconnect if we haven't navigated to the waiting room
        // The waiting room will manage the connection from there
    }
}