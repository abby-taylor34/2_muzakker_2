package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;

public class GameWinActivity extends AppCompatActivity {
    private static final String TAG = "GameWinActivity";

    private TextView winnerText;
    private TextView statsText;
    private Button returnToLobbyButton;
    private UserModel userModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.game_win_activity);

        // Get intent data
        Intent intent = getIntent();
        userModel = intent.getParcelableExtra("user");
        Long winnerId = intent.getLongExtra("winnerId", -1L);
        int kills = intent.getIntExtra("kills", 0);
        int xpGained = intent.getIntExtra("xpGained", 0);
        boolean isWinner = intent.getBooleanExtra("isWinner", false);

        // Initialize views
        winnerText = findViewById(R.id.winnerText);
        statsText = findViewById(R.id.statsText);
        returnToLobbyButton = findViewById(R.id.returnToLobbyButton);

        // Set stats immediately
        statsText.setText(
                "Your stats" + "\n" +
                "Kills: " + kills + "\n" +
                        "XP Gained: " + xpGained
        );

        // Fetch winner's username and display
        if (isWinner) {
            // You won - show VICTORY immediately
            winnerText.setText("VICTORY!");
            winnerText.setTextColor(getResources().getColor(android.R.color.holo_orange_light));
        } else {
            // Someone else won - fetch their username
            fetchWinnerUsername(winnerId);
        }

        // Return to lobby button
        returnToLobbyButton.setOnClickListener(v -> returnToLobby());
    }

    /**
     * Fetch the winner's username from the backend
     */
    private void fetchWinnerUsername(Long winnerId) {
        // Show loading text while fetching
        winnerText.setText("Loading...");
        winnerText.setTextColor(getResources().getColor(android.R.color.holo_orange_light));

        String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/" + winnerId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        String winnerUsername = response.getString("username");

                        // Update UI with winner's name
                        runOnUiThread(() -> {
                            winnerText.setText(winnerUsername + " WINS!");
                            winnerText.setTextColor(getResources().getColor(android.R.color.holo_orange_light));
                        });

                        Log.d(TAG, "Fetched winner username: " + winnerUsername);

                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing username", e);
                        // Fallback to showing ID
                        runOnUiThread(() -> {
                            winnerText.setText("Player " + winnerId + " WINS!");
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching username: " + error.getMessage());
                    // Fallback to showing ID
                    runOnUiThread(() -> {
                        winnerText.setText("Player " + winnerId + " WINS!");
                    });
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void returnToLobby() {
        Intent intent = new Intent(GameWinActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        if (userModel != null) {
            intent.putExtra("UserInfoToStart", userModel);
        }
        startActivity(intent);
        finish();
    }
}