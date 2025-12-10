package cs.mimicry.mimicryfrontend.userInterface.Lobbies;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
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


import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.VolleySingleton;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebsocketListener;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.WaitingRoom.LobbyWaitingRoomActivity;

/**
 * This is the creation and joining of the lobbies websocket as well as the creation and joining of a lobby via HTTP Request
 */
public class CreateLobbyActivity extends AppCompatActivity implements LobbyWebsocketListener {


    private static final String TAG = "CreateLobbyActivity";
    private static final String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080";
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby";
    // private static final String BASE_URL = "http://localhost:8080";
    //private static final String WS_URL = "ws://10.0.2.2:8080";


    private EditText lobbyNameInput;
    private Button createPublicLobby;
    private Button createPrivateLobby;
    private Button createLobbyBackButton;


    private Button deleteLobby;


    private UserModel userModel;
    private LobbyInfo currentLobby;
    private boolean isWebSocketConnected = false;
    private boolean shouldNavigateToWaitingRoom = false;
    private boolean hasJoinedLobby = false;


    /**
     * Gathers the parcelable from the previous activity and sets the websocket listener.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_lobby);


        Intent userIntent = getIntent();
        userModel = (UserModel) userIntent.getParcelableExtra("startPageToCreateLobby");


        if (userModel == null) {
            Toast.makeText(this, "Error: User information missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        // Set WebSocket listener BEFORE any WebSocket operations
        LobbyWebSocketManager.getInstance().setWebSocketListener(this);


        initializeViews();
    }


    /**
     * Helper function which initializes the views and on click listeners
     */
    private void initializeViews() {
        lobbyNameInput = findViewById(R.id.lobby_name_input);
        createPrivateLobby = findViewById(R.id.create_private_button);
        createPublicLobby = findViewById(R.id.create_public_button);
        createLobbyBackButton = findViewById(R.id.create_lobby_back_button);
        deleteLobby = findViewById(R.id.create_lobby_delete_button);

        createPrivateLobby.setOnClickListener(v -> createLobby(true));
        createPublicLobby.setOnClickListener(v -> createLobby(false));
        deleteLobby.setOnClickListener(v -> {deleteLobby();});
        createLobbyBackButton.setOnClickListener(v -> navigateBack());
    }


    /**
     * Create a lobby (public or private) with optional custom name
     * Backend auto-adds creator as participant
     */
    private void createLobby(boolean isPrivate) {
        String lobbyName = lobbyNameInput.getText().toString().trim();


        // Use username as default if no custom name provided
        if (lobbyName.isEmpty()) {
            lobbyName = userModel.getUsername() + "'s Lobby";
        }


        String endpoint = isPrivate ? "/lobbies/private" : "/lobbies/public";
        String url = BASE_URL + endpoint + "?ownerId=" + userModel.getId() + "&name=" + lobbyName;
        System.out.println(url);


        Log.d(TAG, "Creating lobby: " + url);


        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                new JSONObject(),
                response -> handleLobbyCreated(response, isPrivate),
                error -> {
                    String message = "Failed to create lobby";
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String responseBody = new String(error.networkResponse.data);


                        if (statusCode == 400 && responseBody.contains("already owns a lobby")) {
                            message = "You already own a lobby. Please delete it first.";
                        } else {
                            message = "Error: " + statusCode + " - " + responseBody;
                        }
                    }
                    Log.e(TAG, "Lobby creation error: " + message, error);
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                }
        );


        Volley.newRequestQueue(this).add(request);
    }


    /**
     * Handle successful lobby creation response from backend
     */
    private void handleLobbyCreated(JSONObject response, boolean isPrivate) {
        try {
            currentLobby = new LobbyInfo();
            currentLobby.setId(response.getLong("id"));
            currentLobby.setLobbyCode(response.getInt("lobbyCode"));
            currentLobby.setOwnerId((long) userModel.getId());
            currentLobby.setPrivate(isPrivate);


            // Handle lobby name - backend returns it as "name" field
            String lobbyName = response.optString("name", null);
            if (lobbyName == null || lobbyName.isEmpty()) {
                lobbyName = "Lobby " + currentLobby.getLobbyCode();
            }
            currentLobby.setName(lobbyName);


            // Set player counts
            currentLobby.setMaxPlayers(response.optInt("maxPlayers", 4));
            currentLobby.setCurrentPlayers(response.optInt("playerCount", 1));


            // Set status
            String status = response.optString("status", "WAITING");
            currentLobby.setStatus(status);


            Log.d(TAG, "Lobby created successfully - ID: " + currentLobby.getId() +
                    ", Code: " + currentLobby.getLobbyCode() +
                    ", Name: " + currentLobby.getName());


            // Important: Backend automatically creates participant record when lobby is created
            // Now connect to WebSocket and join the session
            connectToWebSocket();


        } catch (JSONException e) {
            Log.e(TAG, "Error parsing lobby response", e);
            Toast.makeText(this, "Error parsing server response", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Establish WebSocket connection for real-time lobby updates
     */
    private void connectToWebSocket() {
        try {
            //Check if already connected
            if (LobbyWebSocketManager.getInstance().isConnected()) {
                Log.d(TAG, "WebSocket already connected, sending join message");
                //Already connected(?), just join the lobby session
                joinLobbySession();
                return;
            }


            URI serverUri = new URI(WS_URL);
            LobbyWebSocketManager.getInstance().connectWebSocket(serverUri);


            Toast.makeText(this, "Connecting to lobby...", Toast.LENGTH_SHORT).show();


        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid WebSocket URL", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
        }
    }


    /**
     * Join the lobby WebSocket session
     * This tells the backend which lobby this WebSocket connection belongs to
     */
    private void joinLobbySession() {
        if (currentLobby == null) {
            Log.e(TAG, "Cannot join session: currentLobby is null");
            return;
        }


        if (hasJoinedLobby) {
            Log.d(TAG, "Already joined lobby session, skipping");
            return;
        }


        Log.d(TAG, "Joining lobby session - userId: " + userModel.getId() +
                ", lobbyCode: " + currentLobby.getLobbyCode());


        LobbyWebSocketManager.getInstance().sendJoinLobby(
                (long) userModel.getId(),
                currentLobby.getLobbyCode()
        );
        System.out.println("hello I am working");


        hasJoinedLobby = true;


        navigateToWaitingRoom();
    }


    /**
     * Navigate to waiting room
     */
    private void navigateToWaitingRoom() {
        if (currentLobby == null) {
            Log.e(TAG, "Cannot navigate: currentLobby is null");
            return;
        }

        shouldNavigateToWaitingRoom = true;

        Log.d(TAG, "Navigating to waiting room - flags set");
        Intent intent = new Intent(this, LobbyWaitingRoomActivity.class);
        intent.putExtra("user", userModel);
        intent.putExtra("lobbyInfo", currentLobby);
        startActivity(intent);
        finish();
    }


    /**
     * Navigate back to main activity
     */
    private void navigateBack() {
        //If we created a lobby but are backing out, we should leave it
        if (currentLobby != null && hasJoinedLobby) {
            LobbyWebSocketManager.getInstance().sendLeaveLobby((long) userModel.getId());
        }


        LobbyWebSocketManager.disconnectWebSocket();
        Intent intent = new Intent(CreateLobbyActivity.this, MainActivity.class);
        intent.putExtra("UserInfoToStart", userModel);
        startActivity(intent);
        finish();
    }


    //WEBSOCKET LISTENER METHODS UNDER HERE ALSO DELETE MAPPING UNTIL I CHANGE WHERE IT IS LOLOL


    /**
     * Calls the joinLobby session message upon websocket connection in order to ensure they're joining the lobby they created.
     * @param handshakedata Information about the server handshake.
     */
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            Log.d(TAG, "WebSocket connected successfully");
            isWebSocketConnected = true;


            // Now that we're connected, join the lobby session
            joinLobbySession();
        });
    }


    /**
     * Switch statement to call towards whatever websocket message was received from the backend
     * @param message The received WebSocket message.
     */
    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                Log.d(TAG, "Received WebSocket message: " + message);
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");


                switch (type) {
                    case "join_success":
                        //System.out.println("I'm recieving a message");
                        handleJoinSuccess(json);
                        break;
                    case "lobby_state":
                        handleLobbyState(json);
                        break;
                    case "error":
                        handleError(json);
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
     * Handle successful join confirmation from backend
     * This means our WebSocket session is now associated with the lobby
     */
    private void handleJoinSuccess(JSONObject json) throws JSONException {
        Long lobbyId = json.getLong("lobbyId");
        Log.d(TAG, "Successfully joined lobby session - lobbyId: " + lobbyId);


        Toast.makeText(this, "Connected to lobby!", Toast.LENGTH_SHORT).show();
    }


    /**
     * Handle lobby state updates from backend
     */
    private void handleLobbyState(JSONObject json) throws JSONException {
        // Update lobby info with current state
        if (currentLobby != null) {
            currentLobby.setCurrentPlayers(json.optInt("playerCount", 0));
            currentLobby.setMaxPlayers(json.optInt("maxPlayers", 4));
            currentLobby.setStatus(json.optString("status", "WAITING"));
        }


        Log.d(TAG, "Lobby state updated - Players: " +
                currentLobby.getCurrentPlayers() + "/" + currentLobby.getMaxPlayers());
    }


    /**
     * Handle error messages from backend
     */
    private void handleError(JSONObject json) throws JSONException {
        String errorMessage = json.getString("message");
        Toast.makeText(this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
        Log.e(TAG, "Server error: " + errorMessage);


        //If we get an error during join, don't navigate
        shouldNavigateToWaitingRoom = false;
        hasJoinedLobby = false;


        //Specific error handling
        if (errorMessage.contains("already in a lobby") ||
                errorMessage.contains("Lobby is full")) {
            //Disconnect and go back
            LobbyWebSocketManager.disconnectWebSocket();
            finish();
        }
    }


    /**
     * Makes sure that the websocket is closed with tagging features as well as setting of boolean logic
     *
     * @param code   The status code indicating the reason for closure.
     * @param reason A human-readable explanation for the closure.
     * @param remote Indicates whether the closure was initiated by the remote endpoint.
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        runOnUiThread(() -> {
            isWebSocketConnected = false;
            String closedBy = remote ? "server" : "local";
            Log.d(TAG, "WebSocket closed by " + closedBy + " - Code: " + code + ", Reason: " + reason);


            // Only show toast if we weren't expecting the close
            if (remote && !isFinishing() && !shouldNavigateToWaitingRoom) {
                Toast.makeText(this, "Connection closed by server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Basic error reporting
     *
     * @param ex The exception that describes the error.
     */
    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> {
            isWebSocketConnected = false;
            Log.e(TAG, "WebSocket error", ex);
            Toast.makeText(this, "Connection error: " + ex.getMessage(), Toast.LENGTH_LONG).show();


            // Reset join flag on error
            hasJoinedLobby = false;
        });
    }


    /**
     * Sets all affiliated objects like lobbyInfo to null before setting the listener to null and disconnecting websocket
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();


        Log.d(TAG, "isFinishing: " + isFinishing());
        Log.d(TAG, "currentLobby: " + (currentLobby != null ? "exists" : "null"));


        // If we successfully created a lobby, we're navigating forward
        // Don't disconnect the WebSocket
        if (currentLobby != null) {
            Log.d(TAG, "Lobby exists - keeping WebSocket alive for waiting room");
            return;
        }


        // If no lobby was created and we're finishing, we're backing out
        if (isFinishing()) {
            Log.d(TAG, "No lobby created - disconnecting WebSocket");
            LobbyWebSocketManager.getInstance().setWebSocketListener(null);
            LobbyWebSocketManager.disconnectWebSocket();
        }
    }


    /**
     * Deletes the lobby via an HTTP JSON Object call.
     */
    private void deleteLobby() {
        String url = BASE_URL + "/lobbies/owner/" + userModel.getId();


        JsonObjectRequest deleteReq = new JsonObjectRequest(
                Request.Method.DELETE,
                url, null,
                response -> {
                    Toast.makeText(this, "Successfully deleted lobby: " + response, Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Lobby deleted successfully");
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        Toast.makeText(this, "No lobby found to delete.", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Lobby not found for deletion (404)");
                    } else {
                        Toast.makeText(this, "Lobby deletion error: " + error, Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Lobby deletion error: " + error.toString());
                    }
                }
        );


        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);
    }
}
