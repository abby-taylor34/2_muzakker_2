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
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebsocketListener;

public class LobbyWaitingRoomActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "LobbyWaitingRoom";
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
    private List<Participant> playersList = new ArrayList<>();
    private PlayersAdapter playersAdapter;
    private boolean isReady = false;
    private boolean isOwner = false;
    private Long myParticipantId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby_waiting_room);

        Intent intent = getIntent();
        currentUser = intent.getParcelableExtra("user");
        lobbyInfo = intent.getParcelableExtra("lobbyInfo");

        if (currentUser == null || lobbyInfo == null) {
            Toast.makeText(this, "Error loading lobby", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        isOwner = lobbyInfo.getOwnerId().equals((long)currentUser.getId());

        Log.d(TAG, "Current User: " + currentUser.getUsername() +
                " (ID: " + currentUser.getId() + ")");
        Log.d(TAG, "Lobby Owner ID: " + lobbyInfo.getOwnerId());

        initializeViews();
        setupRecyclerView();
        updateLobbyInfo();

        LobbyWebSocketManager.getInstance().setWebSocketListener(this);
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

        readyButton.setOnClickListener(v -> toggleReady());
        startGameButton.setOnClickListener(v -> startGame());
        leaveLobbyButton.setOnClickListener(v -> leaveLobby());

        startGameButton.setEnabled(isOwner);
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);
    }

    private void setupRecyclerView() {
        // Pass currentUser.getId() to adapter for comparison
        playersAdapter = new PlayersAdapter(playersList, (long)currentUser.getId());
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
        String url = BASE_URL + "/api/lobby-participants/lobby/" + lobbyInfo.getId();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        Log.d(TAG, "Received participants response: " + response.toString());

                        JSONArray participantsArray = response.getJSONArray("participants");

                        playersList.clear();

                        for (int i = 0; i < participantsArray.length(); i++) {
                            JSONObject participantJson = participantsArray.getJSONObject(i);

                            Participant player = new Participant();
                            player.participantId = participantJson.getLong("participantId");
                            player.userId = (long)currentUser.getId(); // Get actual user ID from backend
                            player.username = participantJson.getString("username");
                            player.ready = participantJson.getBoolean("ready");
                            player.isOwner = participantJson.getBoolean("isOwner");
                            player.characterDecal = participantJson.optString("characterDecal", null);

                            playersList.add(player);

                            Log.d(TAG, "Added player: " + player.username +
                                    " (UserID: " + player.userId +
                                    ", ParticipantID: " + player.participantId + ")");

                            // Store our own participant ID and ready state by matching user ID
                            if (player.userId.equals((long)currentUser.getId())) {
                                myParticipantId = player.participantId;
                                isReady = player.ready;
                                updateReadyButtonState();
                                Log.d(TAG, "Found self - UserID: " + player.userId +
                                        ", ParticipantID: " + myParticipantId);
                            }
                        }

                        runOnUiThread(() -> {
                            playersAdapter.notifyDataSetChanged();
                            updatePlayerCount();
                        });

                        Log.d(TAG, "Loaded " + playersList.size() + " participants");

                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing participants", e);
                        runOnUiThread(() ->
                                Toast.makeText(this, "Error loading players", Toast.LENGTH_SHORT).show()
                        );
                    }
                },
                error -> {
                    Log.e(TAG, "Error loading participants: " + error.getMessage());
                    if (error.networkResponse != null) {
                        Log.e(TAG, "Status code: " + error.networkResponse.statusCode);
                    }
                    runOnUiThread(() ->
                            Toast.makeText(this, "Could not load players", Toast.LENGTH_SHORT).show()
                    );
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
                        // Parse the response - backend returns the updated DTO
                        isReady = response.getBoolean("ready");
                        updateReadyButtonState();

                        // Send WebSocket message to notify other players
                        LobbyWebSocketManager.getInstance().sendReadyStatus(
                                (long)currentUser.getId(),
                                isReady
                        );

                        Toast.makeText(this,
                                isReady ? "You are ready!" : "You are not ready",
                                Toast.LENGTH_SHORT).show();

                        // Update local player list by userId
                        updateParticipantByUserId((long)currentUser.getId(), participant -> {
                            participant.ready = isReady;
                            return true;
                        });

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

    private void startGame() {
        if (!isOwner) {
            Toast.makeText(this, "Only the owner can start the game", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send start game message via WebSocket
        LobbyWebSocketManager.getInstance().sendStartGame(lobbyInfo.getLobbyCode());

        // Or navigate directly (for testing)
        // Intent intent = new Intent(LobbyWaitingRoomActivity.this, GameActivity.class);
        // startActivity(intent);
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
                    // Send WebSocket leave message using our user ID
                    LobbyWebSocketManager.getInstance().sendLeaveLobby((long)currentUser.getId());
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

    // ==================== WEBSOCKET LISTENER METHODS ====================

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
                Log.d(TAG, "Received WebSocket message: " + message);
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
                Log.e(TAG, "Error parsing WebSocket message", e);
            }
        });
    }

    private void handleLobbyState(JSONObject json) throws JSONException {
        Log.d(TAG, "Handling lobby state update");
        // Reload all participants to sync state
        loadParticipantsFromBackend();
        statusText.setText("Status: " + json.optString("status", "Waiting"));
    }

    private void handlePlayerJoined(JSONObject json) throws JSONException {
        String username = json.getString("username");
        Long userId = json.optLong("userId", -1L);

        Log.d(TAG, "Player joined: " + username + " (UserID: " + userId + ")");

        Toast.makeText(this, username + " joined the lobby", Toast.LENGTH_SHORT).show();

        // Reload participants from backend to get complete info
        loadParticipantsFromBackend();
    }

    private void handlePlayerLeft(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String username = json.optString("username", "Player");

        Log.d(TAG, "Player left: " + username + " (UserID: " + userId + ")");

        // Find and remove by userId
        boolean removed = false;
        for (int i = playersList.size() - 1; i >= 0; i--) {
            Participant participant = playersList.get(i);
            if (participant.userId.equals(userId)) {
                playersList.remove(i);
                playersAdapter.notifyItemRemoved(i);
                removed = true;
                Log.d(TAG, "Removed player from list: " + username);
                break;
            }
        }

        if (!removed) {
            Log.w(TAG, "Could not find player to remove: " + username);
            // Fallback: reload from backend
            loadParticipantsFromBackend();
        }

        updatePlayerCount();
        Toast.makeText(this, username + " left the lobby", Toast.LENGTH_SHORT).show();
    }

    private void handlePlayerReady(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        boolean ready = json.getBoolean("ready");
        String username = json.optString("username", "");

        Log.d(TAG, "Player ready update: UserID=" + userId + ", ready=" + ready +
                ", username=" + username);

        // Update participant by userId
        boolean updated = updateParticipantByUserId(userId, participant -> {
            participant.ready = ready;
            return true;
        });

        if (!updated) {
            Log.w(TAG, "Could not find participant to update ready status");
        }

        // Check if all players are now ready
        checkIfAllPlayersReady();
    }

    private void handleCharacterChanged(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String character = json.getString("character");

        Log.d(TAG, "Character changed: UserID=" + userId + ", character=" + character);

        updateParticipantByUserId(userId, participant -> {
            participant.characterDecal = character;
            return true;
        });
    }

    private void handleOwnerChanged(JSONObject json) throws JSONException {
        Long newOwnerId = json.getLong("newOwnerId");
        String newOwnerName = json.getString("newOwnerName");

        Log.d(TAG, "Owner changed to: " + newOwnerName + " (ID: " + newOwnerId + ")");

        lobbyInfo.setOwnerId(newOwnerId);
        isOwner = newOwnerId.equals((long)currentUser.getId());

        // Update owner status in players list by userId
        for (int i = 0; i < playersList.size(); i++) {
            Participant participant = playersList.get(i);
            participant.isOwner = participant.userId.equals(newOwnerId);
            playersAdapter.notifyItemChanged(i);
        }

        // Update UI for owner controls
        startGameButton.setEnabled(isOwner);
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);

        Toast.makeText(this, newOwnerName + " is now the lobby owner",
                Toast.LENGTH_LONG).show();
    }

    private void checkIfAllPlayersReady() {
        if (playersList.isEmpty()) return;

        boolean allReady = true;
        for (Participant player : playersList) {
            if (!player.ready) {
                allReady = false;
                break;
            }
        }

        if (allReady) {
            handleAllPlayersReady();
        }
    }

    private void handleAllPlayersReady() {
        statusText.setText("Status: All players ready!");
        Toast.makeText(this, "All players are ready! Owner can start the game.",
                Toast.LENGTH_SHORT).show();

        if (isOwner) {
            startGameButton.setEnabled(true);
        }
    }

    private void handleGameStart() {
        Toast.makeText(this, "Game is starting!", Toast.LENGTH_SHORT).show();

        Intent gameIntent = new Intent(this, GameActivity.class);
        gameIntent.putExtra("user", currentUser);
        gameIntent.putExtra("lobbyInfo", lobbyInfo);
        startActivity(gameIntent);
        finish();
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
        // Let the leave button handle disconnection
    }

    // ==================== HELPER METHODS ====================

    /**
     * Update a participant in the list by their userId (from currentUser.getId())
     */
    private boolean updateParticipantByUserId(Long userId, ParticipantUpdater updater) {
        for (int i = 0; i < playersList.size(); i++) {
            Participant participant = playersList.get(i);
            if (participant.userId.equals(userId)) {
                if (updater.update(participant)) {
                    playersAdapter.notifyItemChanged(i);
                    Log.d(TAG, "Updated participant: " + participant.username +
                            " (UserID: " + userId + ")");
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Functional interface for updating participants
     */
    private interface ParticipantUpdater {
        boolean update(Participant participant);
    }

    /**
     * Inner class representing a participant in the lobby
     */
    public static class Participant {
        public Long participantId;      //Database participant ID
        public Long userId;              //User's actual ID (from currentUser.getId())
        public String username;
        public boolean ready;
        public String characterDecal;
        public boolean isOwner;
    }
}