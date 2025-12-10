package cs.mimicry.mimicryfrontend.userInterface;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.CreateLobbyActivity;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.publicLobbyActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Bestiary.BestiaryActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile.ProfileActivity;

/**
 * Activity of the main screen where the game is coming from
 */
public class MainActivity extends AppCompatActivity {

    private Button start_button;
    private Button bestiary_button;

    private Button my_account_button;
    private Button create_lobby_button;

    private Button logout_button;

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
        setContentView(R.layout.activity_main);
        Intent userIntent = getIntent();
        UserModel userModel = (UserModel) userIntent.getParcelableExtra("UserInfoToStart");
        //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        start_button = findViewById(R.id.start_button_main);

        bestiary_button = findViewById(R.id.bestiary_button);

        my_account_button = findViewById(R.id.my_account_btn);

        create_lobby_button = findViewById(R.id.create_lobby_button);

        logout_button = findViewById(R.id.logout_button);

        start_button.setOnClickListener(new View.OnClickListener() {
            /**
             * Sends the info over to publicLobbyActivity
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, publicLobbyActivity.class);
                intent.putExtra("StartPageToPublicJoin", userModel);
                startActivity(intent);
            }
        });

        my_account_button.setOnClickListener(new View.OnClickListener() {

            /**
             * Sets the view over to ProfileActivity
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                //start_button.setText(user.getUsername()); //For testing
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("UserInfoToProfile", userModel); //Here we get the user info so that we don't have
                startActivity(intent);                         //to continuously call get functions for user info
            }
        });

        bestiary_button.setOnClickListener(new View.OnClickListener() {

            /**
             * Sets profile over to Bestiary
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                Intent userIntent = getIntent();
                UserModel userModel = (UserModel) userIntent.getParcelableExtra("UserInfoToStart");
                Intent intent = new Intent(MainActivity.this, BestiaryActivity.class);
                intent.putExtra("UserInfoToBestiary", userModel);
                startActivity(intent);
            }
        });

        create_lobby_button.setOnClickListener(new View.OnClickListener() {
            /**
             * Sets the view over to CreateLobbyActivity
             * @param v The view that was clicked.
             */
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CreateLobbyActivity.class);
                intent.putExtra("startPageToCreateLobby", userModel);
                startActivity(intent);
            }
        });

        // button to send user back to login screen
        logout_button.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout?")
                    .setMessage("Return to login.")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        if (userModel != null) {
                            updateUserStatus(userModel);
                        }
                        NotificationsWebSocketManager.getInstance().resetNotificationsWebSocketManager();
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();

        });

    }

    /**
     * Called when user logs out, sets status to OFFLINE
     * @param user logged out user
     */
    private void updateUserStatus(UserModel user) {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/profiles/player/"
                + user.getId() + "/activity-status?status=OFFLINE";

        StringRequest putRequest = new StringRequest(
                Request.Method.PUT,
                url,
                response -> {
                    Log.d("StatusUpdate", "Status updated to: offline");
                },
                error -> {
                    Log.e("StatusUpdate", "Error updating status: " + error.toString());
                }
        ) {
            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";  // Not required but clean
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(putRequest);
    }
}