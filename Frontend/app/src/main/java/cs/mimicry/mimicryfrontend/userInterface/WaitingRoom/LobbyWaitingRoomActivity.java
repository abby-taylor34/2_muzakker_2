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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby_waiting_room);

        // Get user and lobby info from intent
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

        // Set WebSocket listener
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);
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
        int current = lobbyInfo.getCurrentPlayers() > 0 ? lobbyInfo.getCurrentPlayers() : playersList.size();
        int max = lobbyInfo.getMaxPlayers();
        playerCountText.setText("Players: " + current + "/" + max);
    }

    private void toggleReady() {
        isReady = !isReady;
        readyButton.setText(isReady ? "Not Ready" : "Ready");
        readyButton.setBackgroundColor(getResources().getColor(
                isReady ? android.R.color.holo_orange_dark : android.R.color.holo_green_dark
        ));

        // Send ready status to server
        LobbyWebSocketManager.getInstance().sendReadyStatus((long)currentUser.getId(), isReady);

        Toast.makeText(this, isReady ? "You are ready!" : "You are not ready", Toast.LENGTH_SHORT).show();
    }

    private void startGame() {
        if (!isOwner) {
            Toast.makeText(this, "Only the owner can start the game", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if all players are ready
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

        // Send start game message
        LobbyWebSocketManager.getInstance().sendStartGame(lobbyInfo.getLobbyCode());
    }

    private void leaveLobby() {
        // Send leave message
        LobbyWebSocketManager.getInstance().sendLeaveLobby((long)currentUser.getId());

        // Disconnect and go back
        LobbyWebSocketManager.disconnectWebSocket();
        finish();
    }

    // WebSocket Listener Methods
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
        // Update player count
        int playerCount = json.getInt("playerCount");
        int maxPlayers = json.getInt("maxPlayers");
        lobbyInfo.setCurrentPlayers(playerCount);
        lobbyInfo.setMaxPlayers(maxPlayers);
        updatePlayerCount();

        // Update players list if available
        if (json.has("players")) {
            JSONArray playersArray = json.getJSONArray("players");
            playersList.clear();

            for (int i = 0; i < playersArray.length(); i++) {
                JSONObject playerJson = playersArray.getJSONObject(i);
                PlayerInfo player = new PlayerInfo();
                player.userId = playerJson.getLong("userId");
                player.username = playerJson.getString("username");
                player.isReady = playerJson.getBoolean("ready");
                player.isOwner = playerJson.optBoolean("isOwner", false);
                playersList.add(player);
            }

            playersAdapter.notifyDataSetChanged();
        }

        statusText.setText("Status: " + json.optString("status", "Waiting"));
    }

    private void handlePlayerJoined(JSONObject json) throws JSONException {
        String username = json.getString("username");
        Long userId = json.getLong("userId");

        PlayerInfo newPlayer = new PlayerInfo();
        newPlayer.userId = userId;
        newPlayer.username = username;
        newPlayer.isReady = false;
        newPlayer.isOwner = false;

        playersList.add(newPlayer);
        playersAdapter.notifyItemInserted(playersList.size() - 1);

        lobbyInfo.setCurrentPlayers(lobbyInfo.getCurrentPlayers() + 1);
        updatePlayerCount();

        Toast.makeText(this, username + " joined the lobby", Toast.LENGTH_SHORT).show();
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

        lobbyInfo.setCurrentPlayers(lobbyInfo.getCurrentPlayers() - 1);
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
    }

    private void handleAllPlayersReady() {
        statusText.setText("Status: All players ready!");
        Toast.makeText(this, "All players are ready! Owner can start the game.", Toast.LENGTH_SHORT).show();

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

        Toast.makeText(this, newOwnerName + " is now the lobby owner", Toast.LENGTH_LONG).show();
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
        Toast.makeText(this, "The lobby was deleted by the owner", Toast.LENGTH_LONG).show();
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
            Toast.makeText(this, "Connection error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Don't disconnect here - let the leave button handle it
    }

    // Inner class for player info
    public static class PlayerInfo {
        public Long userId;
        public String username;
        public boolean isReady;
        public boolean isOwner;
    }
}