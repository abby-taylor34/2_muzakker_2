package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class MainActivity extends AppCompatActivity {

    private Button start_button;
    private Button bestiary_button;

    private Button my_account_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        start_button = findViewById(R.id.start_button_main);
        bestiary_button = findViewById(R.id.bestiary_button);

        my_account_button = findViewById(R.id.my_account_btn);

        start_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, publicLobbyActivity.class);
                startActivity(intent);
            }
        });

        my_account_button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent userIntent = getIntent();
                User user = (User) userIntent.getParcelableExtra("UserInfoToStart");
                //start_button.setText(user.getUsername());
                Intent intent = new Intent(MainActivity.this, MyAccountActivity.class);
                intent.putExtra("UserInfoToEdit", user);
                startActivity(intent);
            }
        });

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

    }
}