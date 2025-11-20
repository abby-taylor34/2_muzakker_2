package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;

/**
 * @author Corbyn Huynh and Cole Flickinger
 * MainActivity is the main hub of UI for the user to access different activities. Allows the user
 * to travel to activities: Create A Lobby, Join A Lobby, Bestiary, and Profile
 */
public class MainActivity extends AppCompatActivity {

    private Button start_button;
    private Button bestiary_button;

    private Button profile_button;
    private Button create_lobby_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Intent userIntent = getIntent();
        User user = (User) userIntent.getParcelableExtra("UserInfoToStart");

        /* Initialize UI elements */
        start_button = findViewById(R.id.start_button_main);

        bestiary_button = findViewById(R.id.bestiary_button);

        profile_button = findViewById(R.id.my_account_btn);

        create_lobby_button = findViewById(R.id.create_lobby_button);

        /* Click listeners */
        // Button to join a lobby
        start_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, publicLobbyActivity.class);
                intent.putExtra("StartPageToPublicJoin", user);
                startActivity(intent);
            }
        });

        // Button to profile
        profile_button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("UserInfoToProfile", user);
                startActivity(intent);
            }
        });

        // Button to bestiary
        bestiary_button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent userIntent = getIntent();
                User user = (User) userIntent.getParcelableExtra("UserInfoToStart");
                Intent intent = new Intent(MainActivity.this, BestiaryActivity.class);
                intent.putExtra("UserInfoToBestiary", user);
                startActivity(intent);
            }
        });

        // Button to create a lobby
        create_lobby_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CreateLobbyActivity.class);
                intent.putExtra("startPageToCreateLobby", user);
                startActivity(intent);
            }
        });

    }
}