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
import cs.mimicry.mimicryfrontend.userInterface.CreateLobbyActivity;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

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
        String url = BASE_URL + "/api/lobby-participants/lobby/" + lobbyInfo.getId();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        Log.d(TAG, "Received response: " + response.toString());

                        //Gets the participants array
                        JSONArray participantsArray = response.getJSONArray("participants");

                        playersList.clear();

                        for (int i = 0; i < participantsArray.length(); i++) {
                            JSONObject participantJson = participantsArray.getJSONObject(i);

                            Participant player = new Participant();
                            player.participantId = participantJson.getLong("participantId");
                            player.username = participantJson.getString("username");
                            player.ready = participantJson.getBoolean("ready");
                            player.isOwner = participantJson.getBoolean("isOwner");
                            player.characterDecal = participantJson.optString("characterDecal", null);
                            player.participantUserId = (long)currentUser.getId();

                            playersList.add(player);
                            Log.d(TAG, "Added player: " + player.username + " (ID: " + player.participantId + ")");

                            // Store our own participant ID and ready state
                            if (player.username.equals(currentUser.getUsername())) {
                                myParticipantId = player.participantId;
                                isReady = player.ready;
                                updateReadyButtonState();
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
                    if (error.networkResponse != null) {
                        Log.e(TAG, "Status code: " + error.networkResponse.statusCode);
                    }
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
                        // Parse the response - backend returns the updated DTO
                        isReady = response.getBoolean("ready");
                        updateReadyButtonState();

                        // Send WebSocket message to notify other players
                        LobbyWebSocketManager.getInstance().sendReadyStatus(
                                myParticipantId,
                                isReady
                        );

                        Toast.makeText(this,
                                isReady ? "You are ready!" : "You are not ready",
                                Toast.LENGTH_SHORT).show();

                        // Update local player list
                        for (Participant player : playersList) {
                            if (player.participantId.equals(myParticipantId)) {
                                player.ready = isReady;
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

    private void startGame() {
        if (!isOwner) {
            Toast.makeText(this, "Only the owner can start the game", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if all players are ready
        boolean allReady = true;
        for (Participant player : playersList) {
            if (!player.ready) {
                allReady = false;
                break;
            }
        }

        if (!allReady) {
            Toast.makeText(this, "Not all players are ready", Toast.LENGTH_SHORT).show();
            return;
        }

        if (playersList.isEmpty()) {
            Toast.makeText(this, "No players in lobby", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send start game message via WebSocket
        //LobbyWebSocketManager.getInstance().sendStartGame(lobbyInfo.getLobbyCode());
        Intent intent = new Intent(LobbyWaitingRoomActivity.this, GameActivity.class);
        startActivity(intent);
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
                    LobbyWebSocketManager.getInstance().sendLeaveLobby(myParticipantId);
                    LobbyWebSocketManager.disconnectWebSocket();

                    Toast.makeText(this, "Left lobby", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> {
                    Log.e(TAG, "Error leaving lobby: " + error.getMessage());
                    // Still try to leave via WebSocket
                    LobbyWebSocketManager.getInstance().sendLeaveLobby(myParticipantId);
                    LobbyWebSocketManager.disconnectWebSocket();
                    finish();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    // WEBSOCKET LISTENER METHODS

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
        loadParticipantsFromBackend();
        statusText.setText("Status: " + json.optString("status", "Waiting"));
    }

    private void handlePlayerJoined(JSONObject json) throws JSONException {
        String username = json.getString("username");
        Toast.makeText(this, username + " joined the lobby", Toast.LENGTH_SHORT).show();
        loadParticipantsFromBackend();
        for(int i = 0; i < playersList.size(); i++){
            if(!(playersList.get(i).username.equals(username))){
                playersAdapter.notifyItemInserted(i);
            }
        }
    }

    private void handlePlayerLeft(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String username = json.optString("username", "Player");

        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(userId)) {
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
            if (playersList.get(i).participantUserId.equals(userId)) {
                playersList.get(i).ready = ready;
                playersAdapter.notifyItemChanged(i);
                break;
            }
        }

        // Check if all players are now ready
        checkIfAllPlayersReady();
    }

    private void handleCharacterChanged(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String character = json.getString("character");

        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(userId)) {
                playersList.get(i).characterDecal = character;
                playersAdapter.notifyItemChanged(i);
                break;
            }
        }

        Log.d(TAG, "Player " + userId + " changed character to: " + character);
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

    private void handleOwnerChanged(JSONObject json) throws JSONException {
        Long newOwnerId = json.getLong("newOwnerId");
        String newOwnerName = json.getString("newOwnerName");

        lobbyInfo.setOwnerId(newOwnerId);
        isOwner = newOwnerId.equals((long)currentUser.getId());

        // Update owner status in players list
        for (Participant player : playersList) {
            player.isOwner = player.participantId.equals(newOwnerId);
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
        // Let the leave button handle disconnection
    }

    /**
     * Inner class representing a participant in the lobby
     */
    public static class Participant {
        public Long participantId;
        public Long participantUserId;
        public String username;
        public boolean ready;
        public String characterDecal;
        public boolean isOwner;
    }
}