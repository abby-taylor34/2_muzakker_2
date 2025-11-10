//package cs.mimicry.mimicryfrontend.userInterface;
//
//import android.app.AlertDialog;
//import android.content.Intent;
//import android.os.Bundle;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import cs.mimicry.mimicryfrontend.R;
//import cs.mimicry.mimicryfrontend.backendInfo.BestiaryBeastEntry;
//import cs.mimicry.mimicryfrontend.backendInfo.User;
//import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;
//
//import android.view.View;
//import android.widget.ImageButton;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import com.android.volley.Request;
//import com.android.volley.toolbox.JsonArrayRequest;
//import com.android.volley.toolbox.StringRequest;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
///**
// * @author Corbyn Huynh
// * This class has all implementations for showing the player's bestiary book. It shows players
// * all monsters in the game and shows information such as: description, beast item name, the
// * amount of times that the player has killed the beast, and if the player has encountered
// * the beast in-game yet.
// */
//public class BestiaryActivity extends AppCompatActivity {
//    private String BASE_URL;
//    private User user; // the user who is accessing their bestiary
//    private List<BestiaryBeastEntry> userBestiary = new ArrayList<>(); // list of user's beast information
//    private int index = -1; // "page" of the bestiary we are looking at; -1 = cover page
//    private int id; // the user's id for information access
//    private ImageView bestiaryBook; // the image view holder for the bestiary book textures
//    private ImageButton flipLeft; // holder for left flip btn
//    private ImageButton flipRight; // holder for right flip btn
//    private ImageButton back_btn; // holder for back btn
//    private ImageButton clear_bestiary_btn; // holder for clear bestiary btn
//    private ImageView beastImg; // holder for beast image
//    private ImageView itemImg; // holder for beast item image
//    private TextView beastName; // holder for beast's name
//    private TextView itemName; // holder for beast's item name
//    private TextView discovered; // holder for discovered text
//    private TextView killCount; // holder for killcount text
//    private TextView description; // holder for description text
//
//    protected void onCreate(Bundle savedInstanceState) {
//
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_bestiary);
//
//        BASE_URL = getString(R.string.base_url) + "/beastiary";
//
//        // Getting user information from MainActivity
//        Intent userIntent = getIntent();
//        if (userIntent != null) {
//            user = (User) userIntent.getParcelableExtra("UserInfoToBestiary");
//            assert user != null;
//            id = user.getId();
//        }
//
//        /*
//        Initialize UI elements
//         */
//        bestiaryBook = findViewById(R.id.bestiary_book);
//        flipLeft = findViewById(R.id.flip_left);
//        flipRight = findViewById(R.id.flip_right);
//        back_btn = findViewById(R.id.bestiary_back_btn);
//        clear_bestiary_btn = findViewById(R.id.bestiary_clear_btn);
//        beastImg = findViewById(R.id.beast_image);
//        itemImg = findViewById(R.id.beast_item_image);
//        beastName = findViewById(R.id.bestiary_book_beast_name);
//        itemName = findViewById(R.id.bestiary_book_beast_item);
//        discovered = findViewById(R.id.bestiary_book_beast_discovered);
//        killCount = findViewById(R.id.bestiary_book_beast_killcount);
//        description = findViewById(R.id.bestiary_book_beast_description);
//
//        // Populating userBestiary with player's bestiary from backend
//        populateBestiary();
//
//        // flip to previous page
//        flipLeft.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                index = getPageNumber(false);
//                displayPage(index);
//            }
//        });
//
//        // flip to the next page
//        flipRight.setOnClickListener(new View.OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                index = getPageNumber(true);
//                displayPage(index);
//            }
//        });
//
//        // back button to main menu
//        back_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent userIntent = getIntent();
//                User user = (User) userIntent.getParcelableExtra("UserInfoToBestiary");
//                Intent intent = new Intent(BestiaryActivity.this, BestiaryActivity.class);
//                intent.putExtra("UserInfoToStart", user);
//                startActivity(intent);
//
//            }
//        });
//        // clear user's bestiary (resetting) with an AlertDialog to confirm if user is sure to clear
//        // their bestiary.
//        clear_bestiary_btn.setOnClickListener(v -> {
//            new AlertDialog.Builder(this)
//                    .setTitle("Clear bestiary?")
//                    .setMessage("You will permanently clear your bestiary stats. Confirm?")
//                    .setPositiveButton("Yes, clear my bestiary", (dialogue, which) -> {
//                        clearBestiary();
//                    })
//                    .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
//                    .setIcon(android.R.drawable.ic_dialog_alert)
//                    .show();
//        });
//    }
//
//    /**
//     * Populates userBestiary ArrayList<> using a GET call to backend
//     */
//    private void populateBestiary() {
//        String url = BASE_URL + "/player/" + id;
//        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, url, null,
//                response -> {
//
//                    // iterating through the received JSONArray to create each beast
//                    // using the BestiaryBeastEntry
//                    for (int i = 0; i < response.length(); i++) {
//                        try {
//                            JSONObject obj = response.getJSONObject(i);
//                            BestiaryBeastEntry beastEntry = new BestiaryBeastEntry(
//                                obj.getLong("id"),
//                                obj.getString("name"),
//                                obj.getString("description"),
//                                obj.getString("item"),
//                                obj.getString("beastImgPath"),
//                                obj.getString("itemImgPath"),
//                                obj.getBoolean("discovered"),
//                                obj.getInt("killCount")
//                            );
//                            userBestiary.add(beastEntry);
//                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
//                        }
//                    }
//                    // Starts the initial UI elements with the bestiary book cover image
//                    if (!userBestiary.isEmpty()) {
//                        index = -1;
//                        displayPage(index);
//                    } else {
//                        Toast.makeText(this, "No bestiary entries found.", Toast.LENGTH_SHORT);
//                    }
//                }, error -> {
//                    Toast.makeText(this, "Error: " + error.toString(), Toast.LENGTH_SHORT).show();
//        });
//        VolleySingleton.getInstance(this).addToRequestQueue(req);
//    }
//
//    /**
//     * Sends http DELETE request to backend to clear user's bestiary,
//     * sends user back to the bestiary cover page.
//     */
//    private void clearBestiary() {
//        String url = BASE_URL + "/player/" + id + "/erase-all";
//        StringRequest request = new StringRequest(
//                Request.Method.DELETE,
//                url,
//                response -> {
//                    Toast.makeText(this, "Bestiary wiped!", Toast.LENGTH_SHORT).show();
//                    userBestiary.clear();
//                    displayPage(-1);
//                    populateBestiary();
//                },
//                error -> {
//                    Toast.makeText(this, "Error wiping bestiary!", Toast.LENGTH_SHORT).show();
//                }
//        );
//        VolleySingleton.getInstance(this).addToRequestQueue(request);
//    }
//
//    /**
//     * Displays the assets for each respective "page" of the bestiary
//     * @param page the page we want to display
//     */
//    private void displayPage(int page) {
//        // for when the page is -1, hides all open book assets and shows book cover
//        if (page < 0) {
//            bestiaryBook.setImageResource(R.drawable.bestiary_closed);
//            beastImg.setVisibility(View.INVISIBLE);
//            itemImg.setVisibility(View.INVISIBLE);
//            beastName.setVisibility(View.INVISIBLE);
//            itemName.setVisibility(View.INVISIBLE);
//            description.setVisibility(View.INVISIBLE);
//            killCount.setVisibility(View.INVISIBLE);
//            discovered.setVisibility(View.INVISIBLE);
//        } else { // the page is part of the open book, reveal all open book assets and match them to their entry
//            bestiaryBook.setImageResource(R.drawable.bestiary_open);
//            beastName.setText("Name: " + userBestiary.get(page).getName());
//            itemName.setText("Item: " + userBestiary.get(page).getItem());
//            description.setText(userBestiary.get(page).getDescription());
//            killCount.setText(R.string.kill_count + String.valueOf(userBestiary.get(page).getKillCount())); // test for String.valueOf concatenation warning
//            if (userBestiary.get(page).getDiscovered()) {
//                this.discovered.setText(R.string.isDiscovered);
//            } else {
//                this.discovered.setText(R.string.notDiscovered);
//            }
//            String beastImgName = userBestiary.get(page).getBeastImgPath();
//            int beastResId = getResources().getIdentifier(beastImgName, "drawable", getPackageName());
//            beastImg.setImageResource(beastResId);
//            String itemImgName = userBestiary.get(page).getItemImgPath();
//            int itemResId = getResources().getIdentifier(itemImgName, "drawable", getPackageName());
//            itemImg.setImageResource(itemResId);
//            beastImg.setVisibility(View.VISIBLE);
//            itemImg.setVisibility(View.VISIBLE);
//            beastName.setVisibility(View.VISIBLE);
//            itemName.setVisibility(View.VISIBLE);
//            description.setVisibility(View.VISIBLE);
//            killCount.setVisibility(View.VISIBLE);
//            discovered.setVisibility(View.VISIBLE);
//        }
//    }
//
//    /**
//     * Calculates the next page based on flipping direction, and makes sure that page index
//     * does not fall out of bounds
//     * @param direction true if flipped right, false if flipped left
//     * @return the correct page int according to flip
//     */
//    private int getPageNumber(boolean direction) {
//        int newIndex = index;
//        if (direction) {
//            newIndex += 1;
//        } else {
//            newIndex -= 1;
//        }
//        if (newIndex < -1 || newIndex >= userBestiary.size()) {
//            return index;
//        }
//        return newIndex;
//    }
//
//}
