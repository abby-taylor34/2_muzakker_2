package cs.mimicry.mimicryfrontend.userInterface;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationModel;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketListener;

public class NotificationsActivity extends AppCompatActivity implements NotificationsWebSocketListener {

    private Button notifications_back_btn;
    private Button clear_notifications_btn;
    private TextView notifications_txt;
    private ArrayList<NotificationModel> notifications = new ArrayList<>();

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
    }

    private void initializeViews() {

    }


    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {

    }

    @Override
    public void onWebSocketMessage(String message) {

    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {

    }

    @Override
    public void onWebSocketError(Exception ex) {

    }
}
