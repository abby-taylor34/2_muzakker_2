package cs.mimicry.mimicryfrontend.userInterface.Lobbies.WaitingRoom;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
import androidx.activity.OnBackPressedCallback;
=======

>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java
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


import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;


import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

/**
 * Class which contains the websocket logic and receiving info for the joining and readying up in lobbies as well
 * as HTTP functions to ensure things are smooth and caught by the database.
 */
public class LobbyWaitingRoomActivity extends AppCompatActivity implements LobbyWebsocketListener {

    private static final String TAG = "LobbyWaitingRoom";
    private static final String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080";
    //private static final String BASE_URL = "http://localhost:8080";
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby";
    //private static final String WS_URL = "ws://10.0.2.2:8080";


    //UI
    private TextView lobbyNameText;
    private TextView lobbyCodeText;
    private TextView playerCountText;
    private TextView statusText;
    private RecyclerView playersRecyclerView;
    private Button readyButton;
    private Button startGameButton;
    private Button leaveLobbyButton;


    //Data
    private UserModel currentUserModel;
    private LobbyInfo lobbyInfo;
    private List<Participant> playersList = new ArrayList<>();
    private PlayersAdapter playersAdapter;
    private boolean isReady = false;
    private boolean isOwner = false;
    private long myParticipantId;
    private boolean hasJoinedSession = false;
    private boolean isLeaving = false;


    /**
     * initialization of the view from start of view, collects parcelables and such
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lobby_waiting_room);


        //Set listener BEFORE any operations
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);

<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                leaveLobby();
            }
        });
=======
>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java

        Intent intent = getIntent();
        currentUserModel = intent.getParcelableExtra("user");
        System.out.println(currentUserModel.getId());
        lobbyInfo = intent.getParcelableExtra("lobbyInfo");


        if (currentUserModel == null || lobbyInfo == null) {
            Toast.makeText(this, "Error loading lobby", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        isOwner = lobbyInfo.getOwnerId().equals((long) currentUserModel.getId());


        initializeViews();
        setupRecyclerView();
        updateLobbyInfo();


        // Check WebSocket connection state
        if (LobbyWebSocketManager.getInstance().isConnected()) {
            Log.d(TAG, "WebSocket already connected from previous activity");
            // Load participants first, then we'll already be in the session
            loadParticipantsFromBackend();
            //joinLobbySession();
            System.out.println("The person should be joined now");
        } else {
            // Need to connect and join
            connectAndJoinLobby();
        }
    }


    /**
     * Helper method to initialize views from xml file
     */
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


        // Owner controls
        startGameButton.setEnabled(false); // Enable when all ready
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);


        statusText.setText("This needs to become dynamic");
    }


    /**
     * Helper method that calls to helper class that is able to set up and update the recycler view
     */
    private void setupRecyclerView() {
        playersAdapter = new PlayersAdapter(playersList, currentUserModel.getId());
        playersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        playersRecyclerView.setAdapter(playersAdapter);
    }


    /**
     * Call from the websocket that updates the player count in the lobby object
     */
    private void updateLobbyInfo() {
        lobbyNameText.setText(lobbyInfo.getName());
        lobbyCodeText.setText("Lobby Code: " + lobbyInfo.getLobbyCode());
        updatePlayerCount();
    }


    /**
     * Updates the player count in the lobby
     */
    private void updatePlayerCount() {
        int current = playersList.size() > 0 ? playersList.size() : lobbyInfo.getCurrentPlayers();
        int max = lobbyInfo.getMaxPlayers();
        playerCountText.setText("Players: " + current + "/" + max);
    }


    /**
     * Connect to WebSocket and join the lobby session
     */
    private void connectAndJoinLobby() {
        try {
            URI serverUri = new URI(WS_URL);
            LobbyWebSocketManager.getInstance().connectWebSocket(serverUri);
            joinLobbySession();
            Log.d(TAG, "Connecting to WebSocket...");
        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid WebSocket URL", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
            finish();
        }
    }


    /**
     * Join the lobby session via WebSocket
     */
    private void joinLobbySession() {
        if (hasJoinedSession) {
            Log.d(TAG, "Already joined session");
            return;
        }


        LobbyWebSocketManager.getInstance().sendJoinLobby(
                (long) currentUserModel.getId(),
                lobbyInfo.getLobbyCode()
        );


        System.out.println("Is this working?");


        Log.d(TAG, "Joining lobby session - userId: " + currentUserModel.getId() +
                ", lobbyCode: " + lobbyInfo.getLobbyCode());


        hasJoinedSession = true;
    }


    /**
     * Load all participants from backend REST API
     * Called once on startup to get initial state
     */
    private void loadParticipantsFromBackend() {
        String url = BASE_URL + "/api/lobby-participants/lobby/" + lobbyInfo.getId();


        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        Log.d(TAG, "HTTP: Received participants response: " + response.toString());


                        JSONArray participantsArray = response.getJSONArray("participants");
                        playersList.clear();


                        for (int i = 0; i < participantsArray.length(); i++) {
                            JSONObject participantJson = participantsArray.getJSONObject(i);


                            Log.d(TAG, "Raw participant JSON: " + participantJson.toString());


                            Participant player = new Participant();
                            player.participantId = participantJson.getLong("participantId");
                            //myParticipantId = player.participantId;
                            player.participantUserId = participantJson.getLong("userId");
                            System.out.println(player.participantUserId);
                            player.username = participantJson.getString("username");
                            player.ready = participantJson.getBoolean("ready");
                            player.isOwner = participantJson.getBoolean("isOwner");
                            player.characterDecal = participantJson.optString("characterDecal", null);


                            playersList.add(player);
                            Log.d(TAG, "HTTP: Added player: " + player.username +
                                    " (Participant ID: " + player.participantId +
                                    ", User ID: " + player.participantUserId + ")");


                            // Store our own participant ID and ready state
                            if (player.participantUserId.equals((long) currentUserModel.getId())) {
                                myParticipantId = player.participantUserId;
                                isReady = player.ready;
                                updateReadyButtonState();
                                Log.d(TAG, "Found my participant record - ID: " + myParticipantId +
                                        ", User ID: " + player.participantUserId);
                            }
                        }


                        playersAdapter.notifyDataSetChanged();
                        updatePlayerCount();
                        checkIfAllPlayersReady();


                        Log.d(TAG, "Loaded " + playersList.size() + " participants");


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
     * Toggle ready status via WebSocket only
     */
    private void toggleReady() {
        if (!LobbyWebSocketManager.getInstance().isConnected()) {
            Toast.makeText(this, "Error: Not connected to lobby", Toast.LENGTH_SHORT).show();
            return;
        }


        boolean newReadyState = !isReady;


        // Send via WebSocket with USER ID, not participant ID
        LobbyWebSocketManager.getInstance().sendReadyStatus(
                (long) currentUserModel.getId(),  //Need to use the userID
                newReadyState
        );
        System.out.println("UserID = " + (long) currentUserModel.getId());


        // Optimistically update local state
        isReady = newReadyState;
        updateReadyButtonState();


        // Update local player list
        for (Participant player : playersList) {
            if (player.participantUserId != null &&
                    player.participantUserId.equals((long) currentUserModel.getId())) {
                player.ready = isReady;
                playersAdapter.notifyDataSetChanged();
                break;
            }
        }


        Log.d(TAG, "Toggled ready status to: " + newReadyState);
    }


    /**
     * Sets the ready button to match whatever state the lobby participants are in
     */
    private void updateReadyButtonState() {
        readyButton.setText(isReady ? "Not Ready" : "Ready");
        readyButton.setBackgroundColor(getResources().getColor(
                isReady ? android.R.color.holo_orange_dark : android.R.color.holo_green_dark
        ));
    }


    /**
     * Used to initialize the lobbyToGame service as described but not yet implemented in the backend
     */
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


        if (playersList.size() < 2) {
            Toast.makeText(this, "Need at least 2 players to start", Toast.LENGTH_SHORT).show();
            return;
        }


        // Send start game message via WebSocket
        LobbyWebSocketManager.getInstance().sendStartGame((long) currentUserModel.getId());


        statusText.setText("Status: Starting game...");
        startGameButton.setEnabled(false);


        Log.d(TAG, "Start game request sent");
    }


    /**
     * Leave lobby via WebSocket only
     */
    private void leaveLobby() {
        if (isLeaving) {
            Log.d(TAG, "Already leaving, ignoring duplicate call");
            return;
        }


        isLeaving = true;


        // Send WebSocket leave message - backend handles database cleanup
        LobbyWebSocketManager.getInstance().sendLeaveLobby((long) currentUserModel.getId());


        Toast.makeText(this, "Leaving lobby...", Toast.LENGTH_SHORT).show();


        Log.d(TAG, "Leave lobby request sent");

<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
        // Wait for message to be processed, THEN disconnect and navigate
=======

        // Disconnect and finish after short delay to allow message to send
>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java
        new android.os.Handler().postDelayed(() -> {
            LobbyWebSocketManager.disconnectWebSocket();

            // Now navigate to main activity
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("UserInfoToStart", currentUser);
            startActivity(intent);
            finish();
        }, 500);
<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
=======
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("UserInfoToStart", currentUserModel);
        intent.putExtra("lobbyInfo", lobbyInfo);
        startActivity(intent);
        finish();
>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java
    }


    // WEBSOCKET LISTENING METHODS


    /**
     * Opens websocket
     * @param handshakedata Information about the server handshake.
     */
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected");
            statusText.setText("Status: Connected");


            // Join the lobby session
            joinLobbySession();
        });
    }


    /**
     * switch statement that listens to the websocket and calls to specified functions based on what is happening.
     * @param message The received WebSocket message.
     */
    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");


                switch (type) {
                    case "join_success":
                        //System.out.println("join success in switch " + json);
                        handleJoinSuccess(json);
                        break;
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


                    case "game_starting":
                        handleGameStart();
                        break;
                    case "lobby_deleted":
                        handleLobbyDeleted();
                        break;
                    case "leave_success":
                        handleLeaveSuccess();
                        break;
                    case "error":
                        handleError(json);
                        break;
                    default:
                        System.out.println("Hello this isn't working");
                        Log.w(TAG, "Unknown message type: " + type);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing message", e);
            }
        });
    }


    /**
     * Handle successful join confirmation
     */
    private void handleJoinSuccess(JSONObject json) throws JSONException {
        Long lobbyId = json.getLong("lobbyId");
        Long participantId = json.optLong("participantId", -1L); // Get participant ID if sent

        Log.d(TAG, "Join success confirmed - lobbyId: " + lobbyId +
                ", participantId: " + participantId);


        statusText.setText("Status: In Lobby");

<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
        if (participantId != -1L) {
            myParticipantId = participantId;
        }
=======
>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java

        // Load participants now that we're confirmed in the session
        loadParticipantsFromBackend();
    }


    /**
     * Handle lobby state broadcast
     */
    private void handleLobbyState(JSONObject json) throws JSONException {
        Log.d(TAG, "Lobby state update received");


        // Could update lobby metadata here if needed
        String status = json.optString("status", "WAITING");
        statusText.setText("Status: " + status);


        // Refresh participant list to ensure consistency
        loadParticipantsFromBackend();
    }


    /**
     * Handle new player joining
     */
    private void handlePlayerJoined(JSONObject json) throws JSONException {
        String username = json.getString("username");
        Long userId = json.getLong("userId");
        Long participantId = json.optLong("participantId", -1L);


        Log.d(TAG, "Player joined: " + username + " (userId: " + userId +
                ", participantId: " + participantId + ")");


        Toast.makeText(this, username + " joined the lobby", Toast.LENGTH_SHORT).show();


        // Reload to get complete participant data
        loadParticipantsFromBackend();
    }


    /**
     * Handle player leaving
     */
    private void handlePlayerLeft(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String username = json.optString("username", "Player");


        Log.d(TAG, "Player left: " + username + " (userId: " + userId + ")");


        // Remove by user ID
        boolean removed = false;
        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(userId)) {
                playersList.remove(i);
                playersAdapter.notifyItemRemoved(i);
                removed = true;
                break;
            }
        }


        if (removed) {
            updatePlayerCount();
            checkIfAllPlayersReady();
            Toast.makeText(this, username + " left the lobby", Toast.LENGTH_SHORT).show();
        }
    }


    /**
     * Handle player ready status change
     */
    private void handlePlayerReady(JSONObject json) throws JSONException {
<<<<<<< HEAD:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/WaitingRoom/LobbyWaitingRoomActivity.java
        Long userId = json.getLong("userId"); // Changed from participantId
        boolean ready = json.getBoolean("ready");

        Log.d(TAG, "Player ready update - userId: " + userId + ", ready: " + ready);

        // Update by user ID (not participant ID)
        boolean found = false;
        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(userId)) {
=======
        Long participantId = json.getLong("userId");
        boolean ready = json.getBoolean("ready");


        Log.d(TAG, "Player ready update - participantId: " + participantId + ", ready: " + ready);


        // Update by participant ID
        boolean found = false;
        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(participantId)) {
>>>>>>> origin/main:Frontend/app/src/main/java/cs/mimicry/mimicryfrontend/userInterface/Lobbies/WaitingRoom/LobbyWaitingRoomActivity.java
                playersList.get(i).ready = ready;
                playersAdapter.notifyItemChanged(i);
                found = true;
                Log.d(TAG, "Updated player at position " + i);
                break;
            }
        }


        if (!found) {
            Log.w(TAG, "Could not find player with userId: " + userId);
        }


        // Update our own ready state if this is us
        if (userId.equals((long)currentUser.getId())) {
            isReady = ready;
            updateReadyButtonState();
        }


        checkIfAllPlayersReady();
    }


    /**
     * Handle character selection change
     */
    private void handleCharacterChanged(JSONObject json) throws JSONException {
        Long userId = json.getLong("userId");
        String character = json.getString("character");


        Log.d(TAG, "Character changed - userId: " + userId + ", character: " + character);


        // Update by user ID
        for (int i = 0; i < playersList.size(); i++) {
            if (playersList.get(i).participantUserId.equals(userId)) {
                playersList.get(i).characterDecal = character;
                playersAdapter.notifyItemChanged(i);
                break;
            }
        }
    }


    /**
     * Check if all players are ready and update UI
     */
    private void checkIfAllPlayersReady() {
        if (playersList.isEmpty() || playersList.size() < 2) {
            if (isOwner) {
                startGameButton.setEnabled(false);
            }
            return;
        }


        boolean allReady = true;
        for (Participant player : playersList) {
            if (!player.ready) {
                allReady = false;
                break;
            }
        }


        if (allReady) {
            handleAllPlayersReady();
        } else if (isOwner) {
            startGameButton.setEnabled(false);
        }
    }


    /**
     * Handle all players ready notification
     */
    private void handleAllPlayersReady() {
        statusText.setText("Status: All players ready!");


        if (isOwner) {
            startGameButton.setEnabled(true);
            Toast.makeText(this, "All players ready! You can start the game.",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "All players ready! Waiting for owner to start.",
                    Toast.LENGTH_SHORT).show();
        }
    }


    /**
     * Handle ownership transfer
     */
    private void handleOwnerChanged(JSONObject json) throws JSONException {
        Long newOwnerId = json.getLong("newOwnerId");
        String newOwnerName = json.getString("newOwnerName");


        Log.d(TAG, "Owner changed to: " + newOwnerName + " (userId: " + newOwnerId + ")");


        lobbyInfo.setOwnerId(newOwnerId);
        isOwner = newOwnerId.equals((long) currentUserModel.getId());


        // Update owner status in players list by userId
        for (Participant player : playersList) {
            player.isOwner = player.participantUserId.equals(newOwnerId);
        }
        playersAdapter.notifyDataSetChanged();


        // Update UI for owner controls
        startGameButton.setVisibility(isOwner ? Button.VISIBLE : Button.GONE);
        checkIfAllPlayersReady(); // Re-evaluate start button enabled state


        Toast.makeText(this, newOwnerName + " is now the lobby owner",
                Toast.LENGTH_LONG).show();
    }


    /**
     * Handle game start
     */
    private void handleGameStart() {
        Log.d(TAG, "Game starting!");
        Toast.makeText(this, "Game is starting!", Toast.LENGTH_SHORT).show();


        // Navigate to game activity
        Intent gameIntent = new Intent(this, GameActivity.class);
        gameIntent.putExtra("user", currentUserModel);
        gameIntent.putExtra("lobbyInfo", lobbyInfo);
        startActivity(gameIntent);
        finish();
    }


    /**
     * Handle lobby deletion
     */
    private void handleLobbyDeleted() {
        Toast.makeText(this, "The lobby was deleted",
                Toast.LENGTH_LONG).show();
        LobbyWebSocketManager.disconnectWebSocket();
        finish();
    }


    /**
     * Handle successful leave confirmation
     */
    private void handleLeaveSuccess() {
        Log.d(TAG, "Leave confirmed by server");
        // Will disconnect and finish via the delayed handler in leaveLobby()
    }


    /**
     * Handle error messages
     */
    private void handleError(JSONObject json) throws JSONException {
        String errorMessage = json.getString("message");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "Server error: " + errorMessage);


        // Handle specific errors
        if (errorMessage.contains("Not in a lobby") ||
                errorMessage.contains("Lobby not found")) {
            // We're not in the lobby anymore
            LobbyWebSocketManager.disconnectWebSocket();
            finish();
        }
    }


    /**
     * Closes the websocket and renders the lobby status text as diconnected
     *
     * @param code   The status code indicating the reason for closure.
     * @param reason A human-readable explanation for the closure.
     * @param remote Indicates whether the closure was initiated by the remote endpoint.
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket closed: " + reason);


            if (!isLeaving && !isFinishing()) {
                statusText.setText("Status: Disconnected");
                Toast.makeText(this, "Connection lost", Toast.LENGTH_SHORT).show();


                // Could attempt reconnection here
                // For now, just notify user
            }
        });
    }


    /**
     * Describes whatever error is received from the websocket
     * @param ex The exception that describes the error.
     */
    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            Log.e(TAG, "WebSocket error", ex);


            if (!isLeaving && !isFinishing()) {
                Toast.makeText(this, "Connection error: " + ex.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }


    /**
     * Destroys websocket connection
     */
    @Override
    protected void onDestroy() {


        // Clean up listener if we're the current listener
        super.onDestroy();
        if (LobbyWebSocketManager.getInstance() != null) {
            LobbyWebSocketManager.getInstance().setWebSocketListener(null);
        }


        Log.d(TAG, "Activity destroyed");
    }


    /**
     * Inner class representing a participant in the lobby
     */
    public static class Participant {
        public Long participantId;       //The participant record ID
        public Long participantUserId;   //The actual user ID

        public String username;
        public boolean ready;
        public String characterDecal;
        public boolean isOwner;
    }
}
