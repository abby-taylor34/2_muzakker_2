package cs.mimicry.mimicryfrontend.userInterface;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationModel;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsAdapter;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketListener;
import cs.mimicry.mimicryfrontend.backendInfo.NotificationsWebSocketManager;
import cs.mimicry.mimicryfrontend.backendInfo.OnNotificationActionListener;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;

public class NotificationsActivity extends AppCompatActivity implements NotificationsWebSocketListener, OnNotificationActionListener
 {

    private ImageButton notifications_back_btn;
    private Button clear_notifications_btn;
    private TextView notifications_txt;
    private RecyclerView notifications_list;
    private User user;
    private String base_url;
    private String ws_base_url;
    private List<String> notificationJsonStrings;
    private List<NotificationModel> notificationModels;
    private NotificationsWebSocketManager ws_manager;
    private NotificationsAdapter adapter;
    private Gson gson;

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

        // get instance of the notification websocket manager here
        ws_manager = NotificationsWebSocketManager.getInstance();
        ws_manager.setWebSocketListener(NotificationsActivity.this);
        gson = new Gson();
        notificationJsonStrings = new ArrayList<>(ws_manager.getReceivedNotifications());
        notificationModels = parseNotifications(notificationJsonStrings);
        adapter = new NotificationsAdapter(notificationModels);
        notifications_list.setLayoutManager(new LinearLayoutManager(this));
        notifications_list.setAdapter(adapter);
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
            // still left to be implemented
            clearNotifications();
        });
    }

    private List<NotificationModel> parseNotifications(List<String> jsonNotifications) {
        List<NotificationModel> parsedNotifications = new ArrayList<>();
        for (String jsonString : jsonNotifications) {
            try {
                NotificationModel notification = gson.fromJson(jsonString, NotificationModel.class);
                if (notification != null) {
                    parsedNotifications.add(notification);
                }
            } catch (JsonSyntaxException e) {
                Log.e("NotificationsActivity", "Failed to parse received notifications");
            }
        }
        return parsedNotifications;
    }
    private void clearNotifications() {
        // send notification with sender username and id with type CLEAR_NOTIFICATIONS
        NotificationModel newNotification = new NotificationModel();

        newNotification.setMessage("");
        newNotification.setFromUsername(user.getUsername());
        newNotification.setToUsername("");
        newNotification.setFromId(user.getId());
        newNotification.setToId(0);
        newNotification.setType("CLEAR_NOTIFICATIONS");
        newNotification.setTimestamp("");
        newNotification.setRead(false);

        // construct gson

        Gson gson = new Gson();
        String jsonString = gson.toJson(newNotification);
        // send the json string to the websocket
        ws_manager.sendMessage(jsonString);
        notificationModels.clear();
        adapter.notifyDataSetChanged();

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
             Log.d("Friend Request clicked", "TRUE");
             showFriendRequestDialog(notification);
         } else {
             return; // do nothing
         }
     }

     @Override
     public void onNotificationLongPressed(NotificationModel notification) {
        // logic for clear singular notification
     }

     private void showFriendRequestDialog(NotificationModel notification) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Friend request");
        builder.setMessage("Accept friend request from " + notification.getFromUsername());
        builder.setPositiveButton("Accept", (dialog, which) -> {
            createFriendshipResponseNotification(notification, true);
            removeNotificationFromUI(notification);
        });
        builder.setNegativeButton("Reject", (dialog, which) -> {
            createFriendshipResponseNotification(notification, false);
            removeNotificationFromUI(notification);
        });
        builder.show();
     }

     private void createFriendshipResponseNotification(NotificationModel notification, boolean accepted) {
         NotificationModel newNotification = new NotificationModel();

         newNotification.setMessage("");
         newNotification.setFromUsername(notification.getToUsername());
         newNotification.setToUsername(notification.getFromUsername());
         newNotification.setFromId(notification.getToId());
         newNotification.setToId(notification.getFromId());
         newNotification.setType(accepted ? "FRIEND_ACCEPT" : "FRIEND_REJECT");
         newNotification.setTimestamp("");
         newNotification.setRead(false);

         // construct gson

         Gson gson = new Gson();
         String jsonString = gson.toJson(newNotification);
         // send the json string to the websocket
         ws_manager.sendMessage(jsonString);
         friendshipResponsePOST(notification.getFromId(), notification.getToId(), notification.getFromUsername(), accepted);
     }

     private void friendshipResponsePOST(int senderId, int receiverId, String receiverUsername, boolean accepted) {
        String acceptedOrRejected = accepted ? "/accept/" : "/reject/";
        String responseString = accepted ? "accepted " : "rejected ";
        String url = base_url + "/friendship/" + senderId + acceptedOrRejected + receiverId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, null,
                response -> {
                    Toast.makeText(this, "You " + responseString + receiverUsername + "'s friend request.",
                            Toast.LENGTH_SHORT).show();
                }, error -> {
                Toast.makeText(this, "Error making friend request response.", Toast.LENGTH_SHORT).show();
        });
         VolleySingleton.getInstance(this).addToRequestQueue(request);
     }

     private void removeNotificationFromUI(NotificationModel notification) {
        int position = notificationModels.indexOf(notification);
        if (position != -1) {
            notificationModels.remove(position);
            adapter.notifyItemRemoved(position);
        }
     }

 }
