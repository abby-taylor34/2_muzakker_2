//package cs.mimicry.mimicryfrontend.userInterface;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//import com.android.volley.AuthFailureError;
//import com.android.volley.Request;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.JsonObjectRequest;
//import com.android.volley.toolbox.StringRequest;
//import com.android.volley.toolbox.Volley;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.nio.charset.StandardCharsets;
//import java.util.HashMap;
//import java.util.Map;
//
//import cs.mimicry.mimicryfrontend.R;
//import cs.mimicry.mimicryfrontend.backendInfo.User;
//
//public class privateLobbyActivity extends AppCompatActivity {
//
//    private Button privateLobbyJoinButton;
//
//    private EditText privateLobbyEditText;
//
//    private Button privateLobbyBackButton;
//
//    private User user;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_private_lobby);
//
//        Intent userIntent = getIntent();
//        user = (User) userIntent.getParcelableExtra("UserInfoToStart");
//
//        privateLobbyJoinButton = findViewById(R.id.join_private_button);
//
//        privateLobbyEditText = findViewById(R.id.join_private_edit_text);
//
//        privateLobbyBackButton = findViewById(R.id.private_lobby_back_button);
//
//        privateLobbyJoinButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                try {
//                    joinPrivateLobby();
//                } catch (JSONException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//
//        privateLobbyBackButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(privateLobbyActivity.this, publicLobbyActivity.class);
//                intent.putExtra("UserInfoToEdit", user);
//                startActivity(intent);
//            }
//        });
//    }
//
//    void joinPrivateLobby() throws JSONException {
//        String lobbyCodeString = privateLobbyEditText.getText().toString().trim();
//        int lobbyCode = Integer.parseInt(lobbyCodeString);
//        String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies/join/" + lobbyCode;
//        StringRequest putRequest = new StringRequest(
//                Request.Method.GET,
//                url,
//                response -> {
//                    Log.d("Volley", "Success");
//                },
//                error -> {
//                    Log.e("Volley", "Error: " + error.getMessage());
//                }
//        ) {
//            @Override
//            public String getBodyContentType() {
//                // This tells Volley the type of your request body
//                return "application/json; charset=utf-8";
//            }
//
//            @Override
//            public byte[] getBody() {
//                try {
//                    JSONObject jsonBody = new JSONObject();
//                    jsonBody.put("email", user.getEmail());
//                    jsonBody.put("password", "123");
//
//                    // Convert JSON to bytes
//                    return jsonBody.toString().getBytes(StandardCharsets.UTF_8);
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                    return null;
//                }
//            }
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Content-Type", "application/json"); // redundant but sometimes required
//                return headers;
//            }
//        };
//        Volley.newRequestQueue(this).add(putRequest);
//    }
//}