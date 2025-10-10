package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class privateLobbyActivity extends AppCompatActivity {

    private Button privateLobbyJoinButton;

    private EditText privateLobbyEditText;

    private TextView testText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_private_lobby);

        privateLobbyJoinButton = findViewById(R.id.join_private_button);

        privateLobbyEditText = findViewById(R.id.join_private_edit_text);

        testText = findViewById(R.id.testText);

        privateLobbyJoinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                joinPrivateLobby();
            }
        });
    }

    void joinPrivateLobby(){
        String lobbyCodeString = privateLobbyEditText.getText().toString().trim();
        int lobbyCode = Integer.parseInt(lobbyCodeString);
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/join/" + lobbyCode;
        JSONObject jsonBody = new JSONObject(); // create JSONObject for POST request

        // make http request to create new user
        JsonObjectRequest stringRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        //handling the successful JSON object response here
                        try {
                            int privateCode = response.getInt("lobbyCode");
                            testText.setText("private lobby code: " + privateCode);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Handle errors that occur due to Volley
                testText.setText("Error: " + error.getMessage());
                Log.e("Volley", "Error: " + error.getMessage());
            }


        });
        Volley.newRequestQueue(this).add(stringRequest);
    }
}