package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.BestiaryBeastEntry;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;

import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class BestiaryActivity extends AppCompatActivity {

    private static final String TAG = "BestiaryActivity";
    final private String BASE_URL = "http://coms-3090-035.class.las.iastate.edu:8080/beastiary/player/";
    private User user;
    private List<BestiaryBeastEntry> userBestiary = new ArrayList<>();
    private int index = -1;
    private int id;
    private ImageView bestiaryBook;
    private ImageButton flipLeft;
    private ImageButton flipRight;
    private ImageView beastImg;
    private ImageView itemImg;
    private TextView beastName;
    private TextView itemName;
    private TextView discovered;
    private TextView killCount;
    private TextView description;



    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bestiary);

        Intent userIntent = getIntent();
        if (userIntent != null) {
            user = (User) userIntent.getParcelableExtra("UserInfoToBestiary");
            assert user != null;
            id = user.getId();
        }



        /*
        Initialize UI elements
         */
        bestiaryBook = findViewById(R.id.bestiary_book);
        flipLeft = findViewById(R.id.flip_left);
        flipRight = findViewById(R.id.flip_right);
        beastImg = findViewById(R.id.beast_image);
        itemImg = findViewById(R.id.beast_item_image);
        beastName = findViewById(R.id.bestiary_book_beast_name);
        itemName = findViewById(R.id.bestiary_book_beast_item);
        discovered = findViewById(R.id.bestiary_book_beast_discovered);
        killCount = findViewById(R.id.bestiary_book_beast_killcount);
        description = findViewById(R.id.bestiary_book_beast_description);

//        bestiaryBook.setImageResource(R.drawable.bestiary_closed);
//        beastImg.setVisibility(View.INVISIBLE);
//        itemImg.setVisibility(View.INVISIBLE);
//        beastName.setVisibility(View.INVISIBLE);
//        itemName.setVisibility(View.INVISIBLE);
//        description.setVisibility(View.INVISIBLE);
//        killCount.setVisibility(View.INVISIBLE);
//        discovered.setVisibility(View.INVISIBLE);

        populateBestiary();

        flipLeft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                index = getPageNumber(false);
                displayPage(index);
            }
        });

        flipRight.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                index = getPageNumber(true);
                displayPage(index);
            }
        });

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
                        Log.d(TAG, Integer.toString(userBestiary.size()));
                    }
                    if (!userBestiary.isEmpty()) {
                        index = 0;
                        displayPage(index);
                    } else {
                        Toast.makeText(this, "No bestiary entries found.", Toast.LENGTH_SHORT);
                    }
                }, error -> {
                    Toast.makeText(this, "Error: " + error.toString(), Toast.LENGTH_SHORT).show();
        });
        VolleySingleton.getInstance(this).addToRequestQueue(req);
    }

    private void displayPage(int page) {
        if (page < 0) {
            bestiaryBook.setImageResource(R.drawable.bestiary_closed);
            beastImg.setVisibility(View.INVISIBLE);
            itemImg.setVisibility(View.INVISIBLE);
            beastName.setVisibility(View.INVISIBLE);
            itemName.setVisibility(View.INVISIBLE);
            description.setVisibility(View.INVISIBLE);
            killCount.setVisibility(View.INVISIBLE);
            discovered.setVisibility(View.INVISIBLE);
        } else {
            bestiaryBook.setImageResource(R.drawable.bestiary_open);
            // here would be code to display the beast image textures
            beastName.setText(userBestiary.get(page).getName());
            itemName.setText(userBestiary.get(page).getItem());
            description.setText(userBestiary.get(page).getDescription());
            killCount.setText(R.string.kill_count + userBestiary.get(page).getKillCount());
            if (userBestiary.get(page).getDiscovered()) {
                this.discovered.setText(R.string.isDiscovered);
            } else {
                this.discovered.setText(R.string.notDiscovered);
            }
        }
    }

    private int getPageNumber(boolean direction) {
        int newIndex = index;
        if (direction) {
            newIndex += 1;
        } else {
            newIndex -= 1;
        }
        if (newIndex < 0 || newIndex >= userBestiary.size()) {
            return index;
        }
        return newIndex;
    }

}
