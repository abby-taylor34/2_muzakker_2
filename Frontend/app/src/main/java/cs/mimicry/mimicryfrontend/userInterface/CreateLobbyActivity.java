package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class CreateLobbyActivity extends AppCompatActivity {

    private Button createPublicLobby;
    private Button createPrivateLobby;
    private Button deleteLobby;
    private Button createLobbyBackButton;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_lobby);

        Intent userIntent = getIntent();
        user = (User) userIntent.getParcelableExtra("startPageToCreateLobby");

        createPrivateLobby = findViewById(R.id.create_private_button);
        createPublicLobby = findViewById(R.id.create_public_button);
        createLobbyBackButton = findViewById(R.id.create_lobby_back_button);
        deleteLobby = findViewById(R.id.create_lobby_delete_button);

        createPrivateLobby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    createPrivateLobby();
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        createPublicLobby.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                try {
                    createPublicLobby();
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        deleteLobby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteLobby();
            }
        });

        createLobbyBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CreateLobbyActivity.this, MainActivity.class);
                intent.putExtra("UserInfoToEdit", user);
                startActivity(intent);
            }
        });

    }

    void createPrivateLobby() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/private/" + user.getId();
        JSONObject jsonLobby = new JSONObject(); // create JSONObject for POST request

        // make http request to create new user
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonLobby, response -> Toast.makeText(getApplicationContext(), "Response: " + response.toString(), Toast.LENGTH_SHORT).show(),
                error -> {
                    String message;
                    if (error.networkResponse != null) {
                        message = "HTTP " + error.networkResponse.statusCode;
                    } else {
                        message = error.toString();
                    }
                    Toast.makeText(this, "Signup failed: " + message, Toast.LENGTH_SHORT).show();
                });
        Volley.newRequestQueue(this).add(request);
    }

    void createPublicLobby() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/" + user.getId();
        JSONObject jsonLobby = new JSONObject(); // create JSONObject for POST request
        //jsonLobby.put("isPrivate", false);

        // make http request to create new user
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonLobby, response -> Toast.makeText(getApplicationContext(), "Response: " + response.toString(), Toast.LENGTH_SHORT).show(),
                error -> {
                    String message;
                    if (error.networkResponse != null) {
                        message = "HTTP " + error.networkResponse.statusCode;
                    } else {
                        message = error.toString();
                    }
                    Toast.makeText(this, "Signup failed: " + message, Toast.LENGTH_SHORT).show();
                });
        Volley.newRequestQueue(this).add(request);
    }

    void deleteLobby() {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/" + user.getId();
    }
}