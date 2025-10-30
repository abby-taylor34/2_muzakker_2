package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.ProfileFriend;
import cs.mimicry.mimicryfrontend.backendInfo.User;

/**
 * @author Corbyn Huynh
 * This class shows the current user all of their current information such as their current username,
 * The last time they were online, account age, total monsters killed, total games won,
 * and their current friends list (Only visible to the logged in user, invisible when viewing friend profiles)
 */
public class ProfileActivity extends AppCompatActivity {

    final private String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080/";
    private User owner_user;
    private User friend_user;
    private List<ProfileFriend> friendList = new ArrayList<>();
    private int id;
    private boolean isOwner; // if true, display the current logged in user's profile, else display
    // as friend profile (Hide delete account button, search bar, and friends list)
    private ImageButton back_btn;
    private Button search, apply, notifications, delete_account, add_friend, remove_friend;
    private EditText search_bar, username;
    private TextView last_online, account_age, monsters_killed, games_won, friends;
    private ImageView profile_picture;
    private RecyclerView friends_recycler_view;

    // I need to implement logic to tell the application whether to display current client's profile
    // or friends profile

    protected void onCreate(Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // grab user intent for information displaying

        Intent userIntent = getIntent();
        if (userIntent != null) {
            owner_user = (User) userIntent.getParcelableExtra("UserInfoToProfile");
            assert owner_user != null;
            id = owner_user.getId();
        }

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
        username = findViewById(R.id.profile_username_edt);
        last_online = findViewById(R.id.profile_last_online);
        account_age = findViewById(R.id.profile_account_age);
        monsters_killed = findViewById(R.id.profile_monsters_killed);
        games_won = findViewById(R.id.profile_games_won);
        friends = findViewById(R.id.profile_friends_txt);
        profile_picture = findViewById(R.id.profile_pfp);
        friends_recycler_view = findViewById(R.id.profile_friends_recyclerview);

        getFriends(id);

        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // if isOwner is true, player is looking at their own account. Thus sends user back
                // to main.
                if (isOwner) {
                    Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                    intent.putExtra("UserInfoToStart", owner_user);
                    startActivity(intent);
                } else { // else, player is looking at another account, so load the players account
                    // for back functionality.

                }
            }
        });

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String friendUsername = search_bar.getText().toString().trim();
                searchFriend(friendUsername);
            }
        });
    }

    // anticipated methods

    private void getProfile() {
        
    }

    private void getFriends(int id) {
        // logic for GET http request to get JSONarray of user's friends
        // call to displayFriends() in this method
    }

    private void searchFriend(String friendUsername) {
        // logic when "SEARCH" button is clicked, checks if username in search box
        // is valid

        // if username is valid, display AlertDialogue to send friend request or not

        // else if username is invalid, display toast that user is invalid and to search again
    }

    private void sendFriendRequest(String username) {
        // Called from searchFriend() when username is valid
        // sends POST http request to send friend request to searched user
        // Should use websocket to send the friend request to the searched user's client
    }

    private void displayFriends() {
        // logic to show all friends from friendsList[] in scrollView
        // For each friend, display username and their profile picture
        // if friend is clicked, take this user to their profile page (uses this same class,
        // but with the friends list hidden)
    }

    private void displayProfileInfo() {
        // Variables should be set already when this method is called
        // Simply just changes the edit texts to show the user's information
    }















}
