//package cs.mimicry.mimicryfrontend.userInterface;
//
//import android.content.Intent;
//import android.os.Bundle;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//
//import android.view.View;
//import android.widget.Button;
//
//import cs.mimicry.mimicryfrontend.R;
//import cs.mimicry.mimicryfrontend.backendInfo.User;
//
//public class MainActivity extends AppCompatActivity {
//
//    private Button start_button;
//    private Button bestiary_button;
//
//    private Button my_account_button;
//    private Button create_lobby_button;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_main);
//        Intent userIntent = getIntent();
//        User user = (User) userIntent.getParcelableExtra("UserInfoToStart");
//        //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
//
//        start_button = findViewById(R.id.start_button_main);
//
//        bestiary_button = findViewById(R.id.bestiary_button);
//
//        my_account_button = findViewById(R.id.my_account_btn);
//
//        create_lobby_button = findViewById(R.id.create_lobby_button);
//
//        start_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MainActivity.this, publicLobbyActivity.class);
//                startActivity(intent);
//            }
//        });
//
//        my_account_button.setOnClickListener(new View.OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                //start_button.setText(user.getUsername()); //For testing
//                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
//                intent.putExtra("UserInfoToProfile", user); //Here we get the user info so that we don't have
//                startActivity(intent);                         //to continuously call get functions for user info
//            }
//        });
//
//        bestiary_button.setOnClickListener(new View.OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                Intent userIntent = getIntent();
//                User user = (User) userIntent.getParcelableExtra("UserInfoToStart");
//                Intent intent = new Intent(MainActivity.this, BestiaryActivity.class);
//                intent.putExtra("UserInfoToBestiary", user);
//                startActivity(intent);
//            }
//        });
//
//        create_lobby_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MainActivity.this, CreateLobbyActivity.class);
//                intent.putExtra("startPageToCreateLobby", user);
//                startActivity(intent);
//            }
//        });
//
//    }
//}