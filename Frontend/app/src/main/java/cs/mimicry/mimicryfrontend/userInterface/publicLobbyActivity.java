package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;

public class publicLobbyActivity extends AppCompatActivity {

    private Button scroll_view_join_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_public_lobby);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //My current idea for this is that we can create the linear layout for the scroll view
        // in here and iterate through the database for however many lobbies are created.
        //Following this, we can add a refresh button to the lobbies page that will reload
        //the public lobbies only. I think there is also a way to dynamically program this
        //so that only the lobbies with changes are affected. regardless we will have to render everything
        //This also might be lowkey difficult I'm realizing tee hee

        scroll_view_join_button = findViewById(R.id.public_lobby_scroll_view_join_button);

        scroll_view_join_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(publicLobbyActivity.this, GameActivity.class);
                startActivity(intent);
            }
        });


    }
}