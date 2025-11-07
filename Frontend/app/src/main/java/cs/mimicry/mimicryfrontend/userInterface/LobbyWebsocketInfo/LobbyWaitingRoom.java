package cs.mimicry.mimicryfrontend.userInterface.LobbyWebsocketInfo;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import cs.mimicry.mimicryfrontend.R;

public class LobbyWaitingRoom extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lobby_waiting_room);

    }
}