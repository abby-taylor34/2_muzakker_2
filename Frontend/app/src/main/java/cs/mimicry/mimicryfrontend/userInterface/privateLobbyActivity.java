package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.LobbyInfo;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.WaitingRoom.LobbyWaitingRoomActivity;

public class privateLobbyActivity extends AppCompatActivity {

    private Button privateLobbyJoinButton;

    private EditText privateLobbyEditText;

    private Button privateLobbyBackButton;

    private User user;

    private static final String TAG = "PublicLobbyActivity";
    private static final String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080";
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/lobby";
    private static final String LOBBIES_URL = BASE_URL + "/lobbies";
    private static final String JOIN_URL = BASE_URL + "/api/lobby-participants/join";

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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_private_lobby);

        Intent userIntent = getIntent();
        user = (User) userIntent.getParcelableExtra("UserInfoToStart");

        privateLobbyJoinButton = findViewById(R.id.join_private_button);

        privateLobbyEditText = findViewById(R.id.join_private_edit_text);

        privateLobbyBackButton = findViewById(R.id.private_lobby_back_button);

        privateLobbyJoinButton.setOnClickListener(new View.OnClickListener() {
            /**
             * goes to joinPrivateLobby method
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                try {
                    joinPrivateLobby();
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        privateLobbyBackButton.setOnClickListener(new View.OnClickListener() {
            /**
             * Goes to back to the public lobby activity
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(privateLobbyActivity.this, publicLobbyActivity.class);
                intent.putExtra("UserInfoToEdit", user);
                startActivity(intent);
            }
        });
    }

    /**
     * HTTP method for joining the private lobby
     * @throws JSONException
     */
    void joinPrivateLobby() throws JSONException {
        String lobbyCodeString = privateLobbyEditText.getText().toString().trim();
        int lobbyCode = Integer.parseInt(lobbyCodeString);
        System.out.println(lobbyCode);
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/code/" + lobbyCode;
        JsonObjectRequest putRequest = new JsonObjectRequest(
                Request.Method.GET,
                url, null,
                response -> {
                    Log.d("Volley", "Success");
                    joinLobby(response);
                },
                error -> {
                    Log.e("Volley", "Error: " + error.getMessage());
                }
        ) {
            /**
             * Gets the type of the request body
             * @return
             */
            @Override
            public String getBodyContentType() {
                // This tells Volley the type of your request body
                return "application/json; charset=utf-8";
            }

            /**
             * Recieves the data and parses it as bytes
             * @return
             */
            @Override
            public byte[] getBody() {
                try {
                    JSONObject jsonBody = new JSONObject();
                    jsonBody.put("email", user.getEmail());
                    jsonBody.put("password", "123");

                    // Convert JSON to bytes
                    return jsonBody.toString().getBytes(StandardCharsets.UTF_8);
                } catch (JSONException e) {
                    e.printStackTrace();
                    return null;
                }
            }

            /**
             * gets the map of the string from the bytes into the JSON headers
             * @return
             * @throws AuthFailureError
             */
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json"); // redundant but sometimes required
                return headers;
            }
        };
        Volley.newRequestQueue(this).add(putRequest);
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

                Log.d(TAG, "Joining lobby session - userId: " + user.getId() +
                        ", lobbyCode: " + joiningLobby.getLobbyCode());

                LobbyWebSocketManager.getInstance().sendJoinLobby(
                        (long) user.getId(),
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
            joiningLobby.setPrivate(true);
            joiningLobby.setCurrentPlayers(lobbyJson.optInt("playerCount", 0));
            joiningLobby.setMaxPlayers(lobbyJson.optInt("maxPlayers", 4));
            joiningLobby.setOwnerId(lobbyJson.getLong("ownerId"));
            joiningLobby.setStatus(lobbyJson.optString("status", "WAITING"));

            // Build URL with query parameters
            String url = JOIN_URL + "?lobbyCode=" + lobbyCode + "&userId=" + user.getId();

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

        Intent intent = new Intent(privateLobbyActivity.this, LobbyWaitingRoomActivity.class);
        intent.putExtra("user", user);
        intent.putExtra("lobbyInfo", joiningLobby);
        startActivity(intent);
        finish(); // Finish this activity so user can't go back
    }
}

