package cs.mimicry.mimicryfrontend.userInterface.WaitingRoom;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebsocketListener;

public class LobbyWaitingRoomActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "LobbyWaitingRoom";
    //This is so we can change further down the line
    private static final String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080";

    // UI Components
    private TextView lobbyNameText;
    private TextView lobbyCodeText;
    private TextView playerCountText;
    private TextView statusText;
    private RecyclerView playersRecyclerView;
    private Button readyButton;
    private Button startGameButton;
    private Button leaveLobbyButton;

    // Data
    private User currentUser;
    private LobbyInfo lobbyInfo;
    private List<PlayerInfo> playersList = new ArrayList<>();
    private PlayersAdapter playersAdapter;
    private boolean isReady = false;
    private boolean isOwner = false;
    private Long myParticipantId; // Store our participant ID for backend operations

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby_waiting_room);

        //Get user and lobby info from intent
        Intent intent = getIntent();
        currentUser = intent.getParcelableExtra("user");
        lobbyInfo = intent.getParcelableExtra("lobbyInfo");

        if (currentUser == null || lobbyInfo == null) {
            Toast.makeText(this, "Error loading lobby", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        isOwner = lobbyInfo.getOwnerId().equals((long)currentUser.getId());

        initializeViews();
        setupRecyclerView();
        updateLobbyInfo();

        //Set WebSocket listener
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);

        //load initial participants from backend
        loadParticipantsFromBackend();
    }

    private void initializeViews() {
        lobbyNameText = findViewById(R.id.lobby_name_text);
        lobbyCodeText = findViewById(R.id.lobby_code_text);
        playerCountText = findViewById(R.id.player_count_text);
        statusText = findViewById(R.id.status_text);
        playersRecyclerView = findViewById(R.id.players_recycler_view);
        readyButton = findViewById(R.id.ready_button);
        startGameButton = findViewById(R.id.start_game_button);
        leaveLobbyButton = findViewById(R.id.leave_lobby_button);

        // Setup button listeners
        readyButton.setOnClickListener(v -> toggleReady());
        startGameButton.setOnClickListener(v -> startGame());
        leaveLobbyButton.setOnClickListener(v -> leaveLobby());

        // Only owner can start game
        startGameButton.setEnabled(isOwner);
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);
    }

    private void setupRecyclerView() {
        playersAdapter = new PlayersAdapter(playersList, currentUser.getId());
        playersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        playersRecyclerView.setAdapter(playersAdapter);
    }

    private void updateLobbyInfo() {
        lobbyNameText.setText(lobbyInfo.getName());
        lobbyCodeText.setText("Lobby Code: " + lobbyInfo.getLobbyCode());
        updatePlayerCount();
    }

    private void updatePlayerCount() {
        int current = playersList.size() > 0 ? playersList.size() : lobbyInfo.getCurrentPlayers();
        int max = lobbyInfo.getMaxPlayers();
        playerCountText.setText("Players: " + current + "/" + max);
    }

    /**
     * Load all participants for this lobby from the backend REST API
     */
    private void loadParticipantsFromBackend() {
        String url = BASE_URL + "/api/lobby-participants/lobby/" + lobbyInfo.getId(); //getting the info about the lobby

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        playersList.clear(); //Resetting the playerList to be loaded back in

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject participantJson = response.getJSONObject(i);
                            PlayerInfo player = new PlayerInfo();
                            player.participantId = participantJson.getLong("participantId");
                            player.userId = participantJson.getLong("userId");
                            player.username = participantJson.getString("username");
                            player.isReady = participantJson.getBoolean("isReady");
                            player.isOwner = participantJson.getBoolean("isOwner");
                            player.characterDecal = participantJson.optString("characterDecal", null);

                            playersList.add(player);
                            System.out.println(player.username);

                            //Store our own participant ID for later use
                            if (player.userId.equals((long)currentUser.getId())) {
                                myParticipantId = player.participantId;
                                isReady = player.isReady;
                                updateReadyButtonState(); //update the button to whatever state the player/participant is ready for
                            }
                        }

                        playersAdapter.notifyDataSetChanged();
                        updatePlayerCount();

                        Log.d(TAG, "Loaded " + playersList.size() + " participants from backend");

                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing participants", e);
                        Toast.makeText(this, "Error loading players", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Error loading participants: " + error.getMessage());
                    Toast.makeText(this, "Could not load players", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    /**
     * Toggle ready status using the backend REST API
     */
    private void toggleReady() {
        if (myParticipantId == null) {
            Toast.makeText(this, "Error: Participant ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean newReadyState = !isReady;
        String url = BASE_URL + "/api/lobby-participants/" + myParticipantId + "/ready?ready=" + newReadyState;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                null,
                response -> {
                    try {
                        isReady = response.getBoolean("isReady");
                        updateReadyButtonState();

                        // Also send WebSocket message to notify other players in real-time
                        LobbyWebSocketManager.getInstance().sendReadyStatus(
                                (long)currentUser.getId(),
                                isReady
                        );

                        Toast.makeText(this,
                                isReady ? "You are ready!" : "You are not ready",
                                Toast.LENGTH_SHORT).show();

                        // Update local player list
                        for (PlayerInfo player : playersList) {
                            if (player.userId.equals((long)currentUser.getId())) {
                                player.isReady = isReady;
                                playersAdapter.notifyDataSetChanged();
                                break;
                            }
                        }

                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing ready response", e);
                    }
                },
                error -> {
                    Log.e(TAG, "Error updating ready status: " + error.getMessage());
                    Toast.makeText(this, "Failed to update ready status", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void updateReadyButtonState() {
        readyButton.setText(isReady ? "Not Ready" : "Ready");
        readyButton.setBackgroundColor(getResources().getColor(
                isReady ? android.R.color.holo_orange_dark : android.R.color.holo_green_dark
        ));
    }

    /**
     * Check if all players are ready by querying the backend
     */
    private void checkAllPlayersReady() {
        String url = BASE_URL + "/api/lobby-participants/lobby/" + lobbyInfo.getId();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        int readyCount = 0;
                        int totalPlayers = response.length();

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject participant = response.getJSONObject(i);
                            if (participant.getBoolean("isReady")) {
                                readyCount++;
                            }
                        }

                        if (readyCount == totalPlayers && totalPlayers > 0) {
                            handleAllPlayersReady();
                        }

                    } catch (JSONException e) {
                        Log.e(TAG, "Error checking ready status", e);
                    }
                },
                error -> Log.e(TAG, "Error checking ready players: " + error.getMessage())
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void startGame() {
        if (!isOwner) {
            Toast.makeText(this, "Only the owner can start the game", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if all players are ready (using local list)
        boolean allReady = true;
        for (PlayerInfo player : playersList) {
            if (!player.isReady) {
                allReady = false;
                break;
            }
        }

        if (!allReady) {
            Toast.makeText(this, "Not all players are ready", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send start game message via WebSocket
        LobbyWebSocketManager.getInstance().sendStartGame(lobbyInfo.getLobbyCode());
    }

    /**
     * Leave lobby and remove from backend
     */
    private void leaveLobby() {
        if (myParticipantId == null) {
            Toast.makeText(this, "Error leaving lobby", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String url = BASE_URL + "/api/lobby-participants/" + myParticipantId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    // Send WebSocket leave message
                    LobbyWebSocketManager.getInstance().sendLeaveLobby((long)currentUser.getId());

                    // Disconnect and go back
                    LobbyWebSocketManager.disconnectWebSocket();

                    Toast.makeText(this, "Left lobby", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> {
                    Log.e(TAG, "Error leaving lobby: " + error.getMessage());
                    // Still try to leave via WebSocket
                    LobbyWebSocketManager.getInstance().sendLeaveLobby((long)currentUser.getId());
                    LobbyWebSocketManager.disconnectWebSocket();
                    finish();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    //WEBSOCKET LISTENER METHODS

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected to waiting room");
            statusText.setText("Status: Connected");
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");

                switch (type) {
                    case "lobby_state":
                        handleLobbyState(json);
                        break;
                    case "player_joined":
                        handlePlayerJoined(json);
                        break;
                    case "player_left":
                        handlePlayerLeft(json);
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
                    case "start_success":
                        handleGameStart();
                        break;
                    case "lobby_deleted":
                        handleLobbyDeleted();
                        break;
                    case "error":
                        handleError(json);
                        break;
                    default:
                        Log.w(TAG, "Unknown message type: " + type);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing message", e);
            }
        });
    }

    private void handleLobbyState(JSONObject json) throws JSONException {
        // Reload participants from backend to ensure sync
        loadParticipantsFromBackend();

        statusText.setText("Status: " + json.optString("status", "Waiting"));
    }

    private void handlePlayerJoined(JSONObject json) throws JSONException {
        String username = json.getString("username");
        Toast.makeText(this, username + " joined the lobby", Toast.LENGTH_SHORT).show();

        // Reload participants from backend
        loadParticipantsFromBackend();
    }

    private void handlePlayerLeft(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String username = json.optString("username", "Player");

        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).userId.equals(userId)) {
                playersList.remove(i);
                playersAdapter.notifyItemRemoved(i);
                break;
            }
        }

        updatePlayerCount();
        Toast.makeText(this, username + " left the lobby", Toast.LENGTH_SHORT).show();
    }

    private void handlePlayerReady(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        boolean ready = json.getBoolean("ready");

        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).userId.equals(userId)) {
                playersList.get(i).isReady = ready;
                playersAdapter.notifyItemChanged(i);
                break;
            }
        }

        //Check if all players are now ready
        checkAllPlayersReady();
    }

    private void handleCharacterChanged(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String character = json.getString("character");

        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).userId.equals(userId)) {
                playersList.get(i).characterDecal = character;
                playersAdapter.notifyItemChanged(i);
                break;
            }
        }

        Log.d(TAG, "Player " + userId + " changed character to: " + character);
    }

    private void handleAllPlayersReady() {
        statusText.setText("Status: All players ready!");
        Toast.makeText(this, "All players are ready! Owner can start the game.",
                Toast.LENGTH_SHORT).show();

        if (isOwner) {
            startGameButton.setEnabled(true);
        }
    }

    private void handleOwnerChanged(JSONObject json) throws JSONException {
        Long newOwnerId = json.getLong("newOwnerId");
        String newOwnerName = json.getString("newOwnerName");

        lobbyInfo.setOwnerId(newOwnerId);
        isOwner = newOwnerId.equals((long)currentUser.getId());

        // Update owner status in players list
        for (PlayerInfo player : playersList) {
            player.isOwner = player.userId.equals(newOwnerId);
        }
        playersAdapter.notifyDataSetChanged();

        // Update UI for owner controls
        startGameButton.setEnabled(isOwner);
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);

        Toast.makeText(this, newOwnerName + " is now the lobby owner",
                Toast.LENGTH_LONG).show();
    }

    private void handleGameStart() {
        Toast.makeText(this, "Game is starting!", Toast.LENGTH_SHORT).show();

        // TODO: Navigate to game activity
        // Intent gameIntent = new Intent(this, GameActivity.class);
        // gameIntent.putExtra("user", currentUser);
        // gameIntent.putExtra("lobbyInfo", lobbyInfo);
        // startActivity(gameIntent);
        // finish();
    }

    private void handleLobbyDeleted() {
        Toast.makeText(this, "The lobby was deleted by the owner",
                Toast.LENGTH_LONG).show();
        LobbyWebSocketManager.disconnectWebSocket();
        finish();
    }

    private void handleError(JSONObject json) throws JSONException {
        String errorMessage = json.getString("message");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "Server error: " + errorMessage);
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket closed: " + reason);
            statusText.setText("Status: Disconnected");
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
        //We don't disconnect here, and let the leave button handle it
    }

    //INNER CLASS TO HELP MAINTAIN DATA

    /**
     * Enhanced PlayerInfo class with backend fields
     */
    public static class PlayerInfo {
        public Long participantId;  // Backend participant record ID
        public Long userId;
        public String username;
        public boolean isReady;
        public boolean isOwner;
        public String characterDecal;  // Character selection from backend
    }
}