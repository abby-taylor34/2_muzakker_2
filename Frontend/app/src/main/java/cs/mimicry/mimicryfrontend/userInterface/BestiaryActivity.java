package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.BestiaryBeastEntry;
import cs.mimicry.mimicryfrontend.backendInfo.User;

import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class BestiaryActivity extends AppCompatActivity {

    final private String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080/beastiary/player/";
    private User user;
    private List<BestiaryBeastEntry> userBestiary = new ArrayList<>();
    private int index;
    private int id;
    private ImageView beastImg;
    private ImageView itemImg;
    private TextView monsterName;
    private TextView discovered;
    private TextView killCount;
    private TextView description;



    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bestiary);

        Intent userIntent = getIntent();
        if (userIntent != null) {
            user = (User) userIntent.getParcelableExtra("UserInfoToStart");
            assert user != null;
            id = user.getId();
        }
        populateBestiary();






    }

    private void populateBestiary() {
        String url = BASE_URL + id;
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            BestiaryBeastEntry beastEntry = new BestiaryBeastEntry(
                                obj.getLong("id"),
                                obj.getString("name"),
                                obj.getString("description"),
                                obj.getString("item"),
                                obj.getString("beastImgPath"),
                                obj.getString("itemImgPath"),
                                obj.getBoolean("discovered"),
                                obj.getInt("killCount")
                            );
                            userBestiary.add(beastEntry);
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }, error -> {
                    Toast.makeText(this, "Error: " + error.toString(), Toast.LENGTH_SHORT).show();
        });
    }

    private void displayBestiary() {

    }

}
