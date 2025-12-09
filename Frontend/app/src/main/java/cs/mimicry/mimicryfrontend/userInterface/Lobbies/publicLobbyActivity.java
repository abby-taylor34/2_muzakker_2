package cs.mimicry.mimicryfrontend.userInterface.Lobbies;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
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
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.WaitingRoom.LobbyWaitingRoomActivity;

/**
 * Activity for browsing and joining public lobbies.
 *
 * Flow:
 * 1. Load public lobbies from REST API
 * 2. User clicks "Join" on a lobby
 * 3. Send POST request to /api/lobby-participants/join
 * 4. On success, connect to WebSocket
 * 5. Navigate to waiting room
 */
public class publicLobbyActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "PublicLobbyActivity";
    private static final String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080";
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby";
    private static final String LOBBIES_URL = BASE_URL + "/lobbies";
    private static final String JOIN_URL = BASE_URL + "/api/lobby-participants/join";

    private Button goToPrivateLobby;
    private LinearLayout lobbyListContainer;
    private Button publicLobbyBackButton;
    private TextView emptyStateText;

    private UserModel userModel;
    private LobbyInfo joiningLobby;
    private boolean isJoiningLobby = false;

    /**
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_public_lobby);

        // Get user from intent
        Intent userIntent = getIntent();
        userModel = (UserModel) userIntent.getParcelableExtra("StartPageToPublicJoin");

        if (userModel == null) {
            Toast.makeText(this, "Error: User information missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "User: " + userModel.getUsername() + " (ID: " + userModel.getId() + ")");

        // Set this activity as the WebSocket listener
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);

        initializeViews();
        loadPublicLobbies();
    }

    /**
     * This method initializes the view since the onCreate method was getting quite large
     */
    private void initializeViews() {
        lobbyListContainer = findViewById(R.id.linLay);
        goToPrivateLobby = findViewById(R.id.go_to_private_lobby_button);
        publicLobbyBackButton = findViewById(R.id.public_lobby_back_button);

        // Add empty state text (you may need to add this to your XML layout)
        emptyStateText = new TextView(this);
        emptyStateText.setText("No public lobbies available. Create one!");
        emptyStateText.setPadding(20, 20, 20, 20);
        emptyStateText.setVisibility(View.GONE);
        lobbyListContainer.addView(emptyStateText);

        goToPrivateLobby.setOnClickListener(v -> navigateToPrivateLobby());
        publicLobbyBackButton.setOnClickListener(v -> navigateBack());
    }

    /**
     * Load all public lobbies from the backend
     */
    private void loadPublicLobbies() {
        Log.d(TAG, "Loading public lobbies...");

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                LOBBIES_URL + "/public",
                null,
                this::handleLobbiesResponse,
                this::handleLobbiesError
        );

        Volley.newRequestQueue(this).add(request);
    }

    /**
     * Handle successful lobbies response
     */
    private void handleLobbiesResponse(JSONArray response) {
        runOnUiThread(() -> {
            // Clear existing views except empty state text
            int childCount = lobbyListContainer.getChildCount();
            if (childCount > 1) {
                lobbyListContainer.removeViews(1, childCount - 1);
            }

            try {
                Log.d(TAG, "Received " + response.length() + " lobbies");

                if (response.length() == 0) {
                    emptyStateText.setVisibility(View.VISIBLE);
                    return;
                }

                emptyStateText.setVisibility(View.GONE);

                for (int i = 0; i < response.length(); i++) {
                    JSONObject lobby = response.getJSONObject(i);

                    // Only display public lobbies that aren't full
                    boolean isPrivate = lobby.optBoolean("isPrivate", false);
                    int playerCount = lobby.optInt("playerCount", 0);
                    int maxPlayers = lobby.optInt("maxPlayers", 4);
                    String status = lobby.optString("status", "WAITING");

                    if (!isPrivate && playerCount < maxPlayers && "WAITING".equals(status)) {
                        createLobbyRow(lobby);
                    }
                }

            } catch (JSONException e) {
                Log.e(TAG, "Error parsing lobbies", e);
                Toast.makeText(this, "Error loading lobbies", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Handle error loading lobbies
     */
    private void handleLobbiesError(VolleyError error) {
        Log.e(TAG, "Error fetching lobbies", error);
        runOnUiThread(() -> {
            String message = "Error loading lobbies";
            if (error.networkResponse != null) {
                message += " (Code: " + error.networkResponse.statusCode + ")";
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            emptyStateText.setText("Error loading lobbies. Pull to refresh.");
            emptyStateText.setVisibility(View.VISIBLE);
        });
    }

    /**
     * Create a row displaying lobby information with join button
     */
    private void createLobbyRow(JSONObject lobbyJson) {
        try {
            int lobbyCode = lobbyJson.getInt("lobbyCode");
            int playerCount = lobbyJson.optInt("playerCount", 0);
            int maxPlayers = lobbyJson.optInt("maxPlayers", 4);
            String lobbyName = lobbyJson.optString("name", "Lobby " + lobbyCode);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(16, 16, 16, 16);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 8, 0, 8);
            row.setLayoutParams(params);
            row.setBackgroundColor(Color.parseColor("#6E5C51"));

            // Lobby name/code
            TextView lobbyInfoText = new TextView(this);
            lobbyInfoText.setText(lobbyName + "\nCode: " + lobbyCode);
            lobbyInfoText.setTextSize(16);
            lobbyInfoText.setTextColor(Color.parseColor("#FFFFFF"));
            lobbyInfoText.setTypeface(Typeface.SERIF);
            lobbyInfoText.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f
            ));

            // Player count
            TextView playerCountText = new TextView(this);
            playerCountText.setText(playerCount + "/" + maxPlayers);
            playerCountText.setTextSize(16);
            playerCountText.setTextColor(Color.parseColor("#FFFFFF"));
            playerCountText.setTypeface(Typeface.SERIF);
            playerCountText.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));

            // Join button
            Button joinButton = new Button(this);
            joinButton.setText("Join");
            joinButton.setTypeface(Typeface.SERIF);
            joinButton.setTextColor(Color.parseColor("#FFFFFF"));
            joinButton.setBackgroundColor(Color.parseColor("#7D685C"));
            joinButton.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));
            joinButton.setOnClickListener(v -> joinLobby(lobbyJson));

            row.addView(lobbyInfoText);
            row.addView(playerCountText);
            row.addView(joinButton);

            lobbyListContainer.addView(row);

        } catch (JSONException e) {
            Log.e(TAG, "Error creating lobby row", e);
        }
    }

    /**
     * Join a lobby using the REST API, then connect to WebSocket
     */
    private void joinLobby(JSONObject lobbyJson) {
        if (isJoiningLobby) {
            Log.d(TAG, "Already joining a lobby, ignoring duplicate request");
            return;
        }

        try {
            isJoiningLobby = true;

            // Parse lobby information
            int lobbyCode = lobbyJson.getInt("lobbyCode");
            Long lobbyId = lobbyJson.getLong("id");

            Log.d(TAG, "Attempting to join lobby - Code: " + lobbyCode + ", ID: " + lobbyId);

            // Create LobbyInfo object for later use
            joiningLobby = new LobbyInfo();
            joiningLobby.setLobbyCode(lobbyCode);
            joiningLobby.setId(lobbyId);
            joiningLobby.setName(lobbyJson.optString("name", "Lobby " + lobbyCode));
            joiningLobby.setPrivate(false);
            joiningLobby.setCurrentPlayers(lobbyJson.optInt("playerCount", 0));
            joiningLobby.setMaxPlayers(lobbyJson.optInt("maxPlayers", 4));
            joiningLobby.setOwnerId(lobbyJson.getLong("ownerId"));
            joiningLobby.setStatus(lobbyJson.optString("status", "WAITING"));

            // Build URL with query parameters
            String url = JOIN_URL + "?lobbyCode=" + lobbyCode + "&userId=" + userModel.getId();

            Log.d(TAG, "Sending join request to: " + url);
            Toast.makeText(this, "Joining lobby...", Toast.LENGTH_SHORT).show();

            // Send POST request to join lobby
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    null,
                    response -> handleJoinSuccess(response),
                    error -> handleJoinError(error)
            );

            Volley.newRequestQueue(this).add(request);

            navigateToWaitingRoom();

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing lobby info", e);
            Toast.makeText(this, "Error joining lobby", Toast.LENGTH_SHORT).show();
            isJoiningLobby = false;
        }
    }

    /**
     * Handle successful join response from REST API
     */
    private void handleJoinSuccess(JSONObject response) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Successfully joined lobby via REST API: " + response.toString());

                // Now connect to WebSocket for real-time updates
                connectToWebSocket();

                if (joiningLobby == null) {
                    Log.e(TAG, "Cannot join session: currentLobby is null");
                    return;
                }

//                if (hasJoinedLobby) {
//                    Log.d(TAG, "Already joined lobby session, skipping");
//                    return;
//                }

                Log.d(TAG, "Joining lobby session - userId: " + userModel.getId() +
                        ", lobbyCode: " + joiningLobby.getLobbyCode());

                LobbyWebSocketManager.getInstance().sendJoinLobby(
                        (long) userModel.getId(),
                        joiningLobby.getLobbyCode()
                );
                System.out.println("hello I am working");

                //hasJoinedLobby = true;

            } catch (Exception e) {
                Log.e(TAG, "Error processing join success", e);
                Toast.makeText(this, "Error connecting to lobby", Toast.LENGTH_SHORT).show();
                isJoiningLobby = false;
            }
        });
    }

    /**
     * Handle error joining lobby
     */
    private void handleJoinError(VolleyError error) {
        runOnUiThread(() -> {
            isJoiningLobby = false;

            String message = "Failed to join lobby";
            if (error.networkResponse != null) {
                int statusCode = error.networkResponse.statusCode;
                String responseBody = new String(error.networkResponse.data);

                Log.e(TAG, "Join error - Status: " + statusCode + ", Body: " + responseBody);

                if (statusCode == 400) {
                    if (responseBody.contains("full")) {
                        message = "Lobby is full";
                    } else if (responseBody.contains("not found")) {
                        message = "Lobby not found";
                    }
                }
            }

            Log.e(TAG, message, error);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    /**
     * Connect to WebSocket for real-time lobby updates
     */
    private void connectToWebSocket() {
        try {
            // Check if already connected
            if (LobbyWebSocketManager.getInstance().isConnected()) {
                Log.d(TAG, "WebSocket already connected, navigating to waiting room");
                navigateToWaitingRoom();
                return;
            }

            URI serverUri = new URI(WS_URL);
            LobbyWebSocketManager.getInstance().connectWebSocket(serverUri);

            Log.d(TAG, "Connecting to WebSocket: " + WS_URL);
            Toast.makeText(this, "Connecting to lobby...", Toast.LENGTH_SHORT).show();

        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid WebSocket URI", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
            isJoiningLobby = false;
        }
    }

    /**
     * Navigate to the lobby waiting room
     */
    private void navigateToWaitingRoom() {
        if (joiningLobby == null) {
            Log.e(TAG, "Cannot navigate: joiningLobby is null");
            isJoiningLobby = false;
            return;
        }

        Log.d(TAG, "Navigating to waiting room for lobby: " + joiningLobby.getLobbyCode());

        Intent intent = new Intent(publicLobbyActivity.this, LobbyWaitingRoomActivity.class);
        intent.putExtra("user", userModel);
        intent.putExtra("lobbyInfo", joiningLobby);
        startActivity(intent);
        finish(); // Finish this activity so user can't go back
    }

    /**
     * Navigate to private lobby activity
     */
    private void navigateToPrivateLobby() {
        Intent intent = new Intent(publicLobbyActivity.this, privateLobbyActivity.class);
        intent.putExtra("UserInfoToPrivateLobbies", userModel);
        startActivity(intent);
    }

    /**
     * Navigate back to main activity
     */
    private void navigateBack() {
        LobbyWebSocketManager.disconnectWebSocket();
        Intent intent = new Intent(publicLobbyActivity.this, MainActivity.class);
        intent.putExtra("UserInfoToStart", userModel);
        startActivity(intent);
        finish();
    }

    // WEBSOCKET LISTENERS

    /**
     *
     * @param handshakedata Information about the server handshake.
     */
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected - Status: " + handshakedata.getHttpStatus());

            // Navigate to waiting room immediately
            // The REST API already handled joining the lobby
            Toast.makeText(this, "Connected to lobby!", Toast.LENGTH_SHORT).show();
            navigateToWaitingRoom();
        });
    }

    /**
     * Utilizes a switch statement to go to each message in the publicLobbyActivity
     * @param message The received WebSocket message.
     */
    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received WebSocket message: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.optString("type", "");

                // Handle any pre-navigation messages
                switch (type) {
                    case "join_success":
                        //System.out.println("I'm recieving a message");
                        handleJoinSuccess(json);
                        break;
                    case "error":
                        handleWebSocketError(json);
                        break;
                    default:
                        Log.d(TAG, "Received message type: " + type);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing WebSocket message", e);
            }
        });
    }

    /**
     * Handle WebSocket error messages
     */
    private void handleWebSocketError(JSONObject json) throws JSONException {
        String errorMessage = json.optString("message", "Unknown error");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "WebSocket error: " + errorMessage);

        isJoiningLobby = false;
        LobbyWebSocketManager.disconnectWebSocket();
    }

    /**
     *
     * @param code   The status code indicating the reason for closure.
     * @param reason A human-readable explanation for the closure.
     * @param remote Indicates whether the closure was initiated by the remote endpoint.
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            String closedBy = remote ? "server" : "client";
            Log.d(TAG, "WebSocket closed by " + closedBy + " - Code: " + code + ", Reason: " + reason);

            // Only show toast if we weren't expecting the close and activity is still active
            if (remote && !isFinishing() && isJoiningLobby) {
                Toast.makeText(this, "Connection closed", Toast.LENGTH_SHORT).show();
                isJoiningLobby = false;
            }
        });
    }

    /**
     *
     * @param ex The exception that describes the error.
     */
    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            Log.e(TAG, "WebSocket error occurred", ex);

            if (!isFinishing()) {
                Toast.makeText(this, "Connection error: " + ex.getMessage(),
                        Toast.LENGTH_LONG).show();
            }

            isJoiningLobby = false;
        });
    }

    /**
     * checks to see if the websocket is resumed
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Reset joining flag when returning to this activity
        isJoiningLobby = false;
        // Reload lobbies to get updated state
        loadPublicLobbies();
    }

    /**
     * Destroys the websocket listener
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Only disconnect if we're not navigating to the waiting room
        if (!isJoiningLobby) {
            Log.d(TAG, "Activity finishing, cleaning up");
            LobbyWebSocketManager.getInstance().setWebSocketListener(null);
        }
    }
}