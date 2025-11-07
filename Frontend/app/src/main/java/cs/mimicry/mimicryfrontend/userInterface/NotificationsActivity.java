package cs.mimicry.mimicryfrontend.userInterface;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import org.java_websocket.handshake.ServerHandshake;

import java.util.ArrayList;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationModel;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsAdapter;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketListener;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketManager;
import cs.mimicry.mimicryfrontend.backendInfo.OnNotificationActionListener;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class NotificationsActivity extends AppCompatActivity implements NotificationsWebSocketListener, OnNotificationActionListener
 {

    private ImageButton notifications_back_btn;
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

        base_url = "http://coms-3090-035.class.las.iastate.edu:8080";
        ws_base_url = "ws://coms-3090-035.class.las.iastate.edu:8080/notifications/";

        Intent userIntent = getIntent();
        if (userIntent != null) {
            user = (User) userIntent.getParcelableExtra("UserInfoToNotifications");
            assert user != null;
        }


        initializeViews();
        setOnClickListeners();

        adapter = new NotificationsAdapter();
        notifications_list.setLayoutManager(new LinearLayoutManager(this));
        notifications_list.setAdapter(adapter);

        // get instance of the notification websocket manager here
        ws_manager = NotificationsWebSocketManager.getInstance();
        ws_manager.setWebSocketListener(NotificationsActivity.this);
        adapter.setOnNotificationActionListener(this);
    }

    private void initializeViews() {
        notifications_back_btn = findViewById(R.id.notifications_back_btn);
        clear_notifications_btn = findViewById(R.id.notifications_clear_btn);
        notifications_txt = findViewById(R.id.notifications_notifications_txt);
        notifications_list = findViewById(R.id.notifications_recycler_view);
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
        Log.d("NotificationReceived", message);
        Gson gson = new Gson();
        NotificationModel notification = gson.fromJson(message, NotificationModel.class);
        runOnUiThread(() -> adapter.addNotification(notification));
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {

    }

    @Override
    public void onWebSocketError(Exception ex) {

    }

     @Override
     public void onNotificationClicked(NotificationModel notification) {
         if (notification.getType().equals("FRIEND_REQUEST")) {
             showFriendRequestDialog(notification);
         } else {
             return; // do nothing
         }
     }

     private void showFriendRequestDialog(NotificationModel notification) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Friend request");
        builder.setMessage("Accept friend request from " + notification.getFromUsername());
        builder.setPositiveButton("Accept", (dialog, which) -> {
            sendFriendAcceptOrReject(notification, true);
        });
        builder.setNegativeButton("Reject", (dialog, which) -> {
            sendFriendAcceptOrReject(notification, false);
        });
     }

     private void sendFriendAcceptOrReject(NotificationModel notification, boolean accepted) {
         NotificationModel newNotification = new NotificationModel();

         newNotification.setMessage("");
         newNotification.setFromUsername(notification.getFromUsername());
         newNotification.setToUsername(notification.getToUsername());
         newNotification.setType(accepted ? "FRIEND_ACCEPT" : "FRIEND_REJECT");
         newNotification.setTimestamp("");
         newNotification.setRead(false);

         // construct gson

         Gson gson = new Gson();
         String jsonString = gson.toJson(newNotification);
         // send the json string to the websocket
         ws_manager.sendMessage(jsonString);
     }
 }
