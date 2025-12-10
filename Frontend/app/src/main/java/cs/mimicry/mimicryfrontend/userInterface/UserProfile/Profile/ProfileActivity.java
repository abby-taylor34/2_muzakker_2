package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.gson.Gson;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationModel;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsWebSocketListener;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.VolleySingleton;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

/**
 * @author Corbyn Huynh
 * This class is for the user to view their own profile, as well as other player profiles registered
 * in Mimicry.
 * If the user is viewing their own account, they can:
 *      - Search for friends
 *      - Change their username
 *      - Delete their account from Mimicry
 *      - Interact with their friends list
 *      - Access their notifications via notifications button
 * If the user is viewing another profile, the can:
 *      - View the profile's friends list, but cannot interact
 *      - Send a friend request
 *      - Remove them as a friend
 * Both viewing types can see the displayed profile's basic game statistics.
 */
public class ProfileActivity extends AppCompatActivity implements NotificationsWebSocketListener {

    private String base_url;
    private String profile_username;
    private String ws_base_url; //
    private UserModel owner_userModel; // user object of the logged in user
    private final String[] pfpNames = {"pfp_default", "pfp_1", "pfp_2"}; // pfp names from drawables
    private final int[] pfpIds = {R.drawable.pfp_default, R.drawable.pfp_1, R.drawable.pfp_2}; // pfp drawable ids
    private int profile_id = -1; // the id of the current profile the client is viewing
    private List<ProfileFriendModel> friendsList = new ArrayList<ProfileFriendModel>();
    private boolean isOwner = false; // if true, display the current logged in user's profile, else display
    // as friend profile (Hide delete account button, search bar, and friends list)
    private ImageButton back_btn;
    private Button search, apply, notifications, delete_account, add_friend, remove_friend, change_pfp;
    private EditText search_bar, username;
    private TextView last_online, monsters_killed, games_won, account_age;
    private ImageView profile_picture;
    private RecyclerView friends_recycler_view;
    private FriendsListAdapter adapter;
    private NotificationsWebSocketManager wsManager;

    protected void onCreate(Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        base_url = "http://coms-3090-035.class.las.iastate.edu:8080";
        ws_base_url = "ws://coms-3090-035.class.las.iastate.edu:8080/notifications/";

        // get NotificationsWebSocketManager for this activity
       wsManager = NotificationsWebSocketManager.getInstance();

        Intent userIntent = getIntent();
        if (userIntent != null) {
            owner_userModel = (UserModel) userIntent.getParcelableExtra("UserInfoToProfile");
            assert owner_userModel != null;
        }

        // Initialize ALL UI elements
        initializeViews();

        // Set up ALL click listeners ONCE
        setupClickListeners();

        // Load profile data (async)
        int friendId = userIntent.getIntExtra("FriendId", -1);
        if (friendId != -1) {
            getProfile(friendId, owner_userModel.getId());
            getFriends(friendId);
            profile_id = friendId;
        } else {
            getProfile(owner_userModel.getId(), owner_userModel.getId());
            getFriends(owner_userModel.getId());
            profile_id = owner_userModel.getId();
        }

        // set up friendslist Recycler View
        setupFriendsRecyclerView();

        // setup websocket manager
        String ws_url = ws_base_url + owner_userModel.getUsername();
        NotificationsWebSocketManager.getInstance().connectWebSocket(ws_url);
        NotificationsWebSocketManager.getInstance().setWebSocketListener(ProfileActivity.this);

    }

    /**
     * Gets all requested information for the profile via http request, and
     * displays fetched information.
     * @param playerId Id of the user to be viewed
     * @param viewerId Id of the user that is viewing
     */
    private void getProfile(int playerId, int viewerId) {
        // if no playerId is passed, then default to viewing current logged in user's profile
        if (playerId == -1) {
            playerId = viewerId;
        }

        String url = base_url + "/profiles/player/" + playerId + "?viewerId=" + viewerId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("PROFILE_RESPONSE", response.toString());

                    try {

                        JSONObject profileJson = response.getJSONObject("profile");

                        // Extract profile data
                        int profileId = profileJson.getInt("id");
                        String usernameString = profileJson.getString("username");
                        profile_username = usernameString;
                        String statusString = profileJson.getString("status");
                        int membershipDuration = profileJson.optInt("membershipDuration");
                        long lastOnlineString = profileJson.getLong("lastActive");
                        int totalKills = profileJson.getInt("totalKills");
                        int totalWins = profileJson.getInt("totalGamesWon");
                        String pfpName = profileJson.optString("profilePicture", "");

                        // Get ownership/friendship flags
                        boolean isOwnerResponse = profileJson.getBoolean("owner");
                        boolean isFriendResponse = profileJson.getBoolean("friend");

                        // set isOwner boolean for frontend UI display logic
                        this.isOwner = isOwnerResponse;

                        String lastActiveText;
                        if (statusString.equals("OFFLINE")) {
                            Date lastActiveDate = new Date(lastOnlineString);
                            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy h:mm a",
                                    Locale.getDefault());
                            lastActiveText = sdf.format(lastActiveDate);
                        } else {
                            lastActiveText = "Online right now!";
                        }

                        // parse dates from backend


                        // set UI text for profile
                        username.setText(usernameString);
                        last_online.setText(getString(R.string.profile_last_online) + " " + lastActiveText);
                        monsters_killed.setText(getString(R.string.profile_monsters_killed) + " " + totalKills);
                        games_won.setText(getString(R.string.profile_games_won) + " " + totalWins);
                        account_age.setText("Account age: " + membershipDuration + " days old");

                        // logic for displaying the profile image.
                        int pfpId = getResources().getIdentifier(pfpName, "drawable", getPackageName());
                        if (pfpId != 0) {
                            profile_picture.setImageResource(pfpId);
                            profile_picture.setTag(pfpName);

                        } else {
                            profile_picture.setImageResource(R.drawable.pfp_default);
                            profile_picture.setTag("pfp_default");

                        }


                        // after profile information has been updated, display the correct UI
                        setupButtonVisibility(isOwnerResponse, isFriendResponse);

                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing profile data", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
                    Toast.makeText(this, "Failed to fetch profile", Toast.LENGTH_SHORT).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(request);

    }

    /**
     * Gets the list of friends for the requested user ID. Then calls to displayFriends()
     * to update RecyclerView UI to display the friends list for user ID.
     * @param id ID of user we want to get friends list for
     */
    private void getFriends(int id) {
        String url = base_url + "/profiles/player/" + id + "/friends";
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    // clear current friends list for new friends list
                    friendsList.clear();
                    Log.d("FRIENDSLIST", response.toString());

                    // parse friends list information and update friendsList ArrayList
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendObj = response.getJSONObject(i);
                            String friendUsername = friendObj.getString("username");
                            int friendId = friendObj.getInt("userId");
                            String pfpName = friendObj.optString("profilePicture", "");
                            Log.d("PFP_FRIEND", pfpName);
                            friendsList.add(new ProfileFriendModel(friendUsername, friendId, pfpName)); // passing in null for image, we do not have a field for profile pictures yet
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    updateFriendsList(); // update RecyclerView friends list


                }, error -> {
            Toast.makeText(this, "Error: " + error.toString(), Toast.LENGTH_SHORT).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }

    /**
     * Notify adapter that friends list has changed
     */
    private void updateFriendsList() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * Initialize RecyclerView and adapter
     */
    private void setupFriendsRecyclerView() {
        friends_recycler_view.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FriendsListAdapter(friendsList, friend -> {
            if (!isOwner) return;
            Intent intent = new Intent(ProfileActivity.this, ProfileActivity.class);
            intent.putExtra("UserInfoToProfile", owner_userModel);
            intent.putExtra("FriendId", friend.getFriendId());
            startActivity(intent);
        });

        friends_recycler_view.setAdapter(adapter);
    }

    /**
     * Used to search for profiles, and then loads the profile for information and display.
     * @param username the username to be searched and fetched for profile
     */
    private void searchProfile(String username) {
        // grab id via username
        String url = base_url + "/user/byUser/" + username;
        JsonObjectRequest userRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        int playerId = response.getInt("id");  // get id of searched user
                        int viewerId = owner_userModel.getId(); // get id of current client's user

                        // get the profile and display using our requested id
                        getProfile(playerId, viewerId);
                        getFriends(playerId);
                        // keep the id of the profile we are viewing for friend/remove friend functions
                        profile_id = playerId;

                    } catch (JSONException e) {
                        Toast.makeText(this, "Invalid user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "User not found: " + username, Toast.LENGTH_SHORT).show();
                }
        );
        VolleySingleton.getInstance(this).addToRequestQueue(userRequest);
    }

    /**
     * Method is called when add friend is clicked, takes the logged in user's id and the
     * friend receiver's id to create friend request.
     * @param senderId id of the sender
     * @param receiverId id of the receiver
     */
    private void addFriend(int senderId, int receiverId) {
        // this url sends a friend request from senderId to receiverId
        String url = base_url + "/friendship/" + senderId + "/request/" + receiverId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, null,
                response -> {Toast.makeText(this, "Friend request sent!", Toast.LENGTH_SHORT).show();
            sendFriendRequestNotification(owner_userModel.getUsername(), profile_username);}
                ,
                error -> Toast.makeText(this, "Friend request failed", Toast.LENGTH_SHORT).show());

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     *  Method is called when remove friend is clicked, takes sender id and receiver id and creates
     *  DELETE request to remove receiverId from userId's friendlist.
     * @param senderId id of the sender
     * @param receiverId id of the receiver
     */
    private void removeFriend(int senderId, int receiverId) { // shows failed to remove friend because there is no response body, but does work.
        String url = base_url + "/friendship/" + senderId + "/unfriend/" + receiverId;
        Log.d("REMOVE_FRIEND", "Sender id: " + senderId);
        Log.d("REMOVE_FRIEND", "Receiver id: " + receiverId);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> Toast.makeText(this, "Removed friend", Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Failed to remove friend", Toast.LENGTH_SHORT).show());
        VolleySingleton.getInstance(this).addToRequestQueue(request);

    }

    /**
     * Configures visibility for owner buttons vs non-owner buttons
     * @param isOwner true if we want to show owner buttons, false otherwise
     * @param isFriend true if profile is a friend, false if not
     */
    private void setupButtonVisibility(boolean isOwner, boolean isFriend) {
        if (isOwner) {
            // Show owner specific buttons
            notifications.setVisibility(View.VISIBLE);
            delete_account.setVisibility(View.VISIBLE);
            search_bar.setVisibility(View.VISIBLE);
            search.setVisibility(View.VISIBLE);
            apply.setVisibility(View.VISIBLE);
            change_pfp.setVisibility(View.VISIBLE);

            // enable username editing for username EditText
            username.setEnabled(true);

            // Hide friend buttons
            add_friend.setVisibility(View.GONE);
            remove_friend.setVisibility(View.GONE);
        } else {
            // Hide owner specific buttons
            notifications.setVisibility(View.GONE);
            delete_account.setVisibility(View.GONE);
            search_bar.setVisibility(View.GONE);
            search.setVisibility(View.GONE);
            apply.setVisibility(View.GONE);
            change_pfp.setVisibility(View.GONE);

            // disable username editing for username EditText
            username.setEnabled(false);

            // show non-owner buttons (add and remove friend buttons)
            if (isFriend) {
                add_friend.setVisibility(View.GONE);
                remove_friend.setVisibility(View.VISIBLE);
            } else {
                add_friend.setVisibility(View.VISIBLE);
                remove_friend.setVisibility(View.GONE);
            }
        }
    }

    /**
     * helper method that initializes all UI elements for display for profile
     */
    private void initializeViews() {
         /*
        initialize UI elements
         */
        back_btn = findViewById(R.id.profile_back_btn);
        search_bar = findViewById(R.id.profile_search_bar);
        apply = findViewById(R.id.profile_apply_btn);
        notifications = findViewById(R.id.profile_notifications_btn);
        delete_account = findViewById(R.id.profile_delete_account_btn);
        add_friend = findViewById(R.id.profile_add_friend_btn);
        remove_friend = findViewById(R.id.profile_remove_friend_btn);
        search = findViewById(R.id.profile_search_btn);
        change_pfp = findViewById(R.id.profile_change_pfp);
        username = findViewById(R.id.profile_username_edt);
        last_online = findViewById(R.id.profile_last_online);
        monsters_killed = findViewById(R.id.profile_monsters_killed);
        games_won = findViewById(R.id.profile_games_won);
        account_age = findViewById(R.id.profile_account_age);
        profile_picture = findViewById(R.id.profile_pfp);
        friends_recycler_view = findViewById(R.id.profile_friends_recyclerview);
    }

    /**
     * Sets up click listeners for the UI
     */
    private void setupClickListeners() {

        back_btn.setOnClickListener(v -> {
            if (isOwner) { // user is looking at their own profile, send back to main screen
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                intent.putExtra("UserInfoToStart", owner_userModel);
                startActivity(intent);
            } else { // user is looking at another profile, display their own account
                getProfile(owner_userModel.getId(), owner_userModel.getId());
                getFriends(owner_userModel.getId());
                profile_id = owner_userModel.getId();
            }
        });

        // search for profile after text is inputted into search bar
        search.setOnClickListener(v -> {
            Log.d("BUTTON_CLICK", "Search button clicked!");
            String searchedUsername = search_bar.getText().toString().trim();
            if (!searchedUsername.isEmpty()) {
                searchProfile(searchedUsername);
            }
        });

        // confirm friend request send, and then send friend request
        add_friend.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Add friend")
                    .setMessage("Send friend request to this user. Confirm?")
                    .setPositiveButton("Send friend request", (dialogue, which) -> {
                        addFriend(owner_userModel.getId(), profile_id);
                    })
                    .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();

        });

        // confirm friend deletion, and then send DELETE request
        remove_friend.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Remove friend")
                    .setMessage("Remove this friend from your friends list. Confirm?")
                    .setPositiveButton("Confirm remove friend", (dialogue, which) -> {
                        removeFriend(owner_userModel.getId(), profile_id);
                    })
                    .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();

        });

        // confirm for account deletion, then call to send DELETE request
        delete_account.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete account?")
                    .setMessage("You will permanently delete your current user account. Confirm?")
                    .setPositiveButton("Delete account", (dialogue, which) -> {
                        try {
                            deleteUser();
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        });

        // takes user to their notifications page
        notifications.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, NotificationsActivity.class);
            intent.putExtra("UserInfoToNotifications", owner_userModel);
            startActivity(intent);
        });

        // displays interface for user to change their profile picture
        change_pfp.setOnClickListener(v -> {
            displayPfpSelection();
        });

        // when apply is clicked,
        apply.setOnClickListener(v -> {
            String newUsername = username.getText().toString().trim();
            if (newUsername.isEmpty() || newUsername.equals(owner_userModel.getUsername())) {
                Toast.makeText(this,
                                "Username cannot be empty or is the same.", Toast.LENGTH_SHORT)
                        .show();
                username.setText(owner_userModel.getUsername());
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Change username to " + newUsername + "?")
                        .setMessage("Confirm your username change.")
                        .setPositiveButton("Confirm", (dialogue, which) -> {
                            updateUsername(newUsername);
                        })
                        .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
            }
        });
    }

    /**
     * sends http PUT request to change a user's username.
     * @param newUsername the new username for the user
     */
    private void updateUsername(String newUsername) {
        String url = base_url + "/user/" + owner_userModel.getId();

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("username", newUsername);
            jsonBody.put("email", owner_userModel.getEmail());
            jsonBody.put("password", owner_userModel.getPassword());
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                jsonBody,
                response -> {
                    Toast.makeText(this, "Username changed: " + newUsername, Toast.LENGTH_SHORT)
                                    .show();
                    Log.d("UPDATE_USER", "Response: " + response);
                },
                error -> {
                    Toast.makeText(this, "Username change fail." , Toast.LENGTH_SHORT)
                            .show();
                    Log.e("UPDATE_USER", "Error: " + error.toString());
                }
        );

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     * displays a grid of current selectable pfps for user to select, along with a click listener
     * for profile picture changing.
     */
    private void displayPfpSelection() {
        // inflate the pfp grid to UI
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.select_pfp_grid, null);

        GridLayout grid = dialogView.findViewById(R.id.profiles_pfp_grid);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // iterate through the current pfps and add them to the grid
        for (int i = 0; i < pfpIds.length; i++) {
            int pfpId = pfpIds[i];
            String pfpName = pfpNames[i];

            ImageView pfp = new ImageView(this);
            pfp.setImageResource(pfpId);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 250;
            params.height = 250;
            params.setMargins(16, 16, 16, 16);
            pfp.setLayoutParams(params);

            pfp.setScaleType(ImageView.ScaleType.CENTER_CROP);

            pfp.setTag(pfpName);

            // set click listener for selection
            pfp.setOnClickListener(v -> {
                String selectedPfp = (String) v.getTag();
                profile_picture.setImageResource(pfpId);
                profile_picture.setTag(selectedPfp);


                // send PUT request to update pfp change
                updatePfp(selectedPfp);
                dialog.dismiss();
            });
            grid.addView(pfp);
        }
        dialog.show();

    }

    /**
     * sends PUT request to backend to change pfps for profile
     * @param selected the selected profile picture name
     */
    private void updatePfp(String selected) {
        Log.d("PFP_UPDATE", selected);
        String url = base_url + "/profiles/player/" + owner_userModel.getId() + "/profile-pic?profilePicture=" +
                selected;

        StringRequest request = new StringRequest(Request.Method.PUT, url,
                response -> {
            Log.d("PFP_UPDATE", "Profile picture updated success.");
                }, error -> {
            Log.e("PFP_UPDATE", "Profile picture updated failure", error);
        }) {
            @Override
            public byte[] getBody() {
                return new byte[0];
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    /**
     * sends delete request to delete owner user's account
     */
    private void deleteUser() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/" + owner_userModel.getId();

        StringRequest deleteReq = new StringRequest(
                Request.Method.DELETE, url,
                response -> Toast.makeText(this, "Successfully deleted account.", Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        startActivity(intent);
    }

    /*
    WEBSOCKET METHODS
     */

    /**
     * constructs a friend request notification object to send over websocket
     * @param senderUsername username of the sender
     * @param receiverUsername username of the receiver
     */
    private void sendFriendRequestNotification(String senderUsername, String receiverUsername) {


        // Construct Friend request Notification
        NotificationModel n = new NotificationModel();
        n.setMessage("");
        n.setFromUsername(senderUsername);
        n.setToUsername(receiverUsername);

        // new to and from id fields
        n.setFromId(owner_userModel.getId());
        n.setToId(profile_id);
        n.setType("FRIEND_REQUEST");
        n.setTimestamp(0);
        n.setRead(false);

        // construct gson
        Gson gson = new Gson();
        String jsonString = gson.toJson(n);
        // send the json string to the websocket
        wsManager.sendMessage(jsonString);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
           Toast.makeText(this, "Websocket connection successfully opened", Toast.LENGTH_SHORT).show();
        });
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        wsManager.disconnectWebSocket();
    }
}