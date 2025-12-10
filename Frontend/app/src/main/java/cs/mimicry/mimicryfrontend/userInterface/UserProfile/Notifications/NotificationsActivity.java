package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;

import org.java_websocket.handshake.ServerHandshake;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile.ProfileActivity;
import cs.mimicry.mimicryfrontend.userInterface.VolleySingleton;

/**
 * @author Corbyn Huynh
 * This class displays all past and incoming notifications to the logged in user in a list.
 * User can receive:
 *      - Friend requests, friend request rejects, friend request accepts
 *      - Server broadcasts
 *      - Admin broadcasts
 * User can accept/reject friend requests by clicking on friend requests.
 * User can delete singular notifications by long clicking on any notification,
 * except for friend requests.
 * User can also clear all read notifications.
 */
public class NotificationsActivity extends AppCompatActivity implements NotificationsWebSocketListener, OnNotificationActionListener
 {

    private ImageButton notifications_back_btn; // back btn to profile
    private Button clear_notifications_btn, send_admin_msg_btn; // clear notifications btn
    private RecyclerView notifications_list; // recycler view that holds notifications
    private UserModel userModel; // current user object
    private String base_url; // http url
    private List<NotificationModel> notificationModels; // current list of notifications for adapter
    private NotificationsWebSocketManager ws_manager; // notification websocket manager
    private NotificationsAdapter adapter; // adapter for recycler view
    private Gson gson; // gson

     /**
      * Sets up UI for NotificationsActivity.
      * - Grabs logged-in user object to perform actions and receive information
      * - Initializes UI elements and listeners
      * - Receives notifications that have been sent since ProfileActivity's activation, along
      *     with notifications that are being sent in real-time to the user, which are then
      *     displayed in UI
      * @param savedInstanceState If the activity is being re-initialized after
      *     previously being shut down then this Bundle contains the data it most
      *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
      *
      */
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        base_url = "http://coms-3090-035.class.las.iastate.edu:8080";

        // grab user object from ProfileActivity
        Intent userIntent = getIntent();
        if (userIntent != null) {
            userModel = (UserModel) userIntent.getParcelableExtra("UserInfoToNotifications");
            assert userModel != null;
        }

        // initialize UI elements
        initializeViews();
        setOnClickListeners();

        // get instance of the notification websocket manager here
        ws_manager = NotificationsWebSocketManager.getInstance();
        ws_manager.setWebSocketListener(NotificationsActivity.this);

        // instantiate a Gson object for notification sending
        gson = new Gson();

        // receive notification json strings that were sent from Notifications web socket
        notificationModels = ws_manager.getReceivedNotifications();

        // set up adapter for notification recycler view, and notification click listeners
        adapter = new NotificationsAdapter(notificationModels);
        notifications_list.setLayoutManager(new LinearLayoutManager(this));
        notifications_list.setAdapter(adapter);
        adapter.setOnNotificationActionListener(this);
    }

     /**
      * Method to initialize UI elements all at once
      */
    private void initializeViews() {
        notifications_back_btn = findViewById(R.id.notifications_back_btn);
        clear_notifications_btn = findViewById(R.id.notifications_clear_btn);
        notifications_list = findViewById(R.id.notifications_recycler_view);
        if (!userModel.getIs_Admin()) {
            send_admin_msg_btn.setVisibility(View.GONE);
        }
    }

     /**
      * Sets up the main NotificationActivity click listeners
      */
    private void setOnClickListeners() {

        // send user back to Profile page, and pass user object back
        notifications_back_btn.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationsActivity.this, ProfileActivity.class);
            intent.putExtra("UserInfoToProfile", userModel);
            startActivity(intent);
        });

        // clear user notifications from UI and database
        clear_notifications_btn.setOnClickListener(v -> {
            // still left to be implemented
            clearNotifications();
        });

        send_admin_msg_btn.setOnClickListener(v -> {
            sendAdminMessage();
        });




    }

     private void sendAdminMessage() {
         EditText message = new EditText(this);
         message.setInputType(InputType.TYPE_CLASS_TEXT);
         AlertDialog.Builder builder = new AlertDialog.Builder(this);
         builder.setTitle("Enter admin broadcast");
         builder.setView(message);

         builder.setPositiveButton("Send broadcast", new DialogInterface.OnClickListener() {
             @Override
             public void onClick(DialogInterface dialog, int which) {
                 String msg = message.getText().toString();
                 NotificationModel broadcast = new NotificationModel();
                 broadcast.setMessage(msg);
                 broadcast.setFromUsername(userModel.getUsername());
                 broadcast.setToUsername("");
                 broadcast.setFromId(userModel.getId());
                 broadcast.setToId(0);
                 broadcast.setType("ADMIN_BROADCAST");
                 broadcast.setTimestamp(0);
                 broadcast.setRead(false);
                 String jsonString = gson.toJson(broadcast);
                 ws_manager.sendMessage(jsonString);

             }
         });
         builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
             @Override
             public void onClick(DialogInterface dialog, int which) {
                 dialog.cancel();
             }
         });
         builder.show();
     }

     /**
      * sends a notification with type CLEAR_NOTIFICATIONS to clear user's notifications,
      * and updates UI
      */
    private void clearNotifications() {
        for (NotificationModel n : notificationModels) {
            if (n.getType().equals("FRIEND_REQUEST")) {
                Toast.makeText(this, "You cannot clear your notifications at this time.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // send notification with sender username and id with type CLEAR_NOTIFICATIONS
        NotificationModel newNotification = new NotificationModel();

        // construct the NotificationModel object to be sent over websocket
        newNotification.setMessage("");
        newNotification.setFromUsername(userModel.getUsername());
        newNotification.setToUsername("");
        newNotification.setFromId(userModel.getId());
        newNotification.setToId(0);
        newNotification.setType("CLEAR_NOTIFICATIONS");
        newNotification.setTimestamp(0);
        newNotification.setRead(false);

        // construct gson
        Gson gson = new Gson();
        String jsonString = gson.toJson(newNotification);

        // send the json string to the websocket, and update UI
        ws_manager.sendMessage(jsonString);
        notificationModels.clear();
        ws_manager.receivedNotifications.clear();
        adapter.notifyDataSetChanged();

    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {

    }

    @Override
    public void onWebSocketMessage(String message) {
        Log.d("NotificationReceived", message);
        Gson gson = new Gson();
        // convert incoming notifications into NotificationModel object, then add to recyclerView
        NotificationModel notification = gson.fromJson(message, NotificationModel.class);
        runOnUiThread(() -> adapter.addNotification(notification));
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {

    }

    @Override
    public void onWebSocketError(Exception ex) {

    }

     /**
      * Click listener for friend request notifications
      * @param notification the notification that was clicked
      */
     @Override
     public void onNotificationClicked(NotificationModel notification) {
         // check if notification type is a FRIEND_REQUEST
         if (notification.getType().equals("FRIEND_REQUEST")) {
             Log.d("Friend Request clicked", "TRUE");
             // show alert dialog
             showFriendRequestDialog(notification);
         }
         // else, do nothing.
     }

     @Override
     public void onNotificationLongPressed(NotificationModel notification) {
        // logic for clear singular notification
         if (!notification.getType().equals("FRIEND_REQUEST")) {
            showClearSingleNotificationDialog(notification);
         }
     }

     private void showClearSingleNotificationDialog(NotificationModel notification) {
         AlertDialog.Builder builder = new AlertDialog.Builder(this);
         builder.setTitle("Clear this notification?");
         builder.setMessage("Confirm.");
         builder.setPositiveButton("Delete", (dialog, which) -> {
             clearSingleNotification(notification);

         });
         builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
         builder.show();
     }

     /**
      * Shows an alert dialog to accept or reject a friend request from notification's sender
      * @param notification friend request notification
      */
     private void showFriendRequestDialog(NotificationModel notification) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Friend request");
        builder.setMessage("Accept friend request from " + notification.getFromUsername());
        builder.setPositiveButton("Accept", (dialog, which) -> {
            // send accepted response notification to sender
            createFriendshipResponseNotification(notification, true);
            removeNotificationFromUI(notification);
            clearSingleNotification(notification);
        });
        builder.setNegativeButton("Reject", (dialog, which) -> {
            // send rejected response notification to sender
            createFriendshipResponseNotification(notification, false);
            removeNotificationFromUI(notification);
            clearSingleNotification(notification);
        });
        builder.show();
     }

     /**
      * Creates a friend request response notification from the current user to the request's
      * sender.
      * @param notification the original friend request notification object
      * @param accepted true if current user accepted, false if user accepted.
      */
     private void createFriendshipResponseNotification(NotificationModel notification, boolean accepted) {
         // build the notification to be sent
         NotificationModel newNotification = new NotificationModel();
         newNotification.setMessage("");
         newNotification.setFromUsername(notification.getToUsername());
         newNotification.setToUsername(notification.getFromUsername());
         newNotification.setFromId(notification.getToId());
         newNotification.setToId(notification.getFromId());
         newNotification.setType(accepted ? "FRIEND_ACCEPT" : "FRIEND_REJECT");
         newNotification.setTimestamp(0);
         newNotification.setRead(false);

         // construct json string for the notification using Gson
         String jsonString = gson.toJson(newNotification);
         // send the json notification string through NotificationsWebSocketManager instance
         ws_manager.sendMessage(jsonString);
         // update friendship status
         friendshipResponsePOST(notification.getFromId(), notification.getToId(), notification.getFromUsername(), accepted);
     }

     /**
      * Sends a POST friendship accept/reject
      * @param senderId id of the sender
      * @param receiverId id of the receiver
      * @param receiverUsername the username of the receiver
      * @param accepted true if accepted, false if rejected
      */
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

     public void clearSingleNotification(NotificationModel n) {

         NotificationModel clear = new NotificationModel();
         clear.setNotifId(n.getNotifId());
         clear.setToUsername(n.getToUsername());
         clear.setType("CLEAR_SINGLE_NOTIFICATION");
         String jsonString = gson.toJson(clear);
         ws_manager.sendMessage(jsonString);
         removeNotificationFromUI(n);
         Log.d("CLEAR_SINGLE_NOTIF", jsonString);
     }

     /**
      * Removes singular notification from UI
      * @param notification to be removed
      */
     private void removeNotificationFromUI(NotificationModel notification) {
         ws_manager.receivedNotifications.remove(notification);
        int position = notificationModels.indexOf(notification);
        if (position != -1) {
            notificationModels.remove(position);
            adapter.notifyItemRemoved(position);
        }
     }

 }
