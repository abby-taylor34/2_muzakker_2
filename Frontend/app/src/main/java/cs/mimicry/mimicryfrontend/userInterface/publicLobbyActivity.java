package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;

public class publicLobbyActivity extends AppCompatActivity {

    private Button scroll_view_join_button;
    private TextView testText;

    private LinearLayout linLay;

    private static final String url = "http://coms-3090-035.class.las.iastate.edu:8080/lobbies";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_public_lobby);
        //My current idea for this is that we can create the linear layout for the scroll view
        // in here and iterate through the database for however many lobbies are created.
        //Following this, we can add a refresh button to the lobbies page that will reload
        //the public lobbies only. I think there is also a way to dynamically program this
        //so that only the lobbies with changes are affected. Regardless we will have to render everything
        //This also might be lowkey difficult, I'm realizing tee hee

        //Thinking about how to do this: We need to put linearLayouts inside of the scrollview

        linLay = findViewById(R.id.linLay);


        JsonArrayRequest stringRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        //handling the successful JSON object response here
                        try {
                            for(int i = 0; i < response.length(); i++){
                                JSONObject lobby = response.getJSONObject(i);
                                int lobbyCode = lobby.getInt("lobbyCode");
                                int playerCount = lobby.getInt("playerCount");
                                boolean is_private = lobby.getBoolean("private");
                                if(!is_private){
                                    LinearLayout row = new LinearLayout(getApplicationContext());
                                    row.setOrientation(LinearLayout.HORIZONTAL);
                                    row.setPadding(5,5,5,5);
                                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT);
                                    row.setLayoutParams(params);

                                    TextView lobbyNumberText = new TextView(getApplicationContext());
                                    lobbyNumberText.setText("code: " + lobbyCode);
                                    lobbyNumberText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                                    TextView playerCountText = new TextView(getApplicationContext());
                                    playerCountText.setText("players: " + playerCount + "/4");
                                    playerCountText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                                    Button joinLobbyButton = new Button(getApplicationContext());
                                    joinLobbyButton.setText("Join!");
                                    joinLobbyButton.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                                    row.addView(lobbyNumberText);
                                    row.addView(playerCountText);
                                    row.addView(joinLobbyButton);

                                    linLay.addView(row);

                                }
                                //testText.setText("" + lobbyCode);
                            }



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