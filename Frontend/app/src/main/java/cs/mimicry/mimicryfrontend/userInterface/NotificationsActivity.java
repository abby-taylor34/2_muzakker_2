package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationModel;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsAdapter;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketListener;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketManager;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class NotificationsActivity extends AppCompatActivity implements NotificationsWebSocketListener {

    private Button notifications_back_btn;
    private Button clear_notifications_btn;
    private TextView notifications_txt;
    private RecyclerView notifications_list;
    private User user;
    private String base_url;
    private String ws_base_url;
    private NotificationsWebSocketManager ws_manager;
    private NotificationsAdapter adapter;


    private ArrayList<NotificationModel> notifications = new ArrayList<>();

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        base_url = getString(R.string.base_url);
        ws_base_url = "ws://10.0.2.2:8080/notifications/";

        Intent intent = getIntent();
        user = (User) intent.getParcelableExtra("UserInfoToProfile");

        initializeViews();
        setOnClickListeners();

        adapter = new NotificationsAdapter();
        notifications_list.setLayoutManager(new LinearLayoutManager(this));
        notifications_list.setAdapter(adapter);

        // get instance of the notification websocket manager here
        ws_manager = NotificationsWebSocketManager.getInstance();
        ws_manager.setWebSocketListener(NotificationsActivity.this);
    }

    private void initializeViews() {
        notifications_back_btn.findViewById(R.id.notifications_back_btn);
        clear_notifications_btn.findViewById(R.id.notifications_clear_btn);
        notifications_txt.findViewById(R.id.notifications_notifications_txt);
        notifications_list.findViewById(R.id.notifications_recycler_view);
    }

    private void setOnClickListeners() {
        // send user back to their profile page
        notifications_back_btn.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationsActivity.this, ProfileActivity.class);
            intent.putExtra("UserInfoToProfile", user);
            startActivity(intent);
        });

        clear_notifications_btn.setOnClickListener(v -> {

        });
    }


    private void clearNotifications(String senderUsername, String receiverUsername) {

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
