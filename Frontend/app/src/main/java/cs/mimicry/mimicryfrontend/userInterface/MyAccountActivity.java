//package cs.mimicry.mimicryfrontend.userInterface;
//
//import android.app.AlertDialog;
//import android.content.Intent;
//import android.os.Build;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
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
//import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;
//
///**
// * @author Corbyn Huynh and Cole Flickinger
// * Represents a screen that shows the user their account information such as current username
// * and the account's associated email. Also allows for user to delete their account from our application,
// * along with the ability to change their username.
// */
//public class MyAccountActivity extends AppCompatActivity {
//
//    private EditText username;
//    private Button delete_account_btn;
//    private Button back_btn;
//    private Button apply_changes_btn;
//    private TextView email;
//    private String id;
//    private TextView testText;
//    private User user;
//
//
//    protected void onCreate(Bundle savedInstanceState) {
//
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_account);
//
//        /*
//        Initialize UI elements
//         */
//        username = findViewById(R.id.my_account_username);
//        delete_account_btn = findViewById(R.id.delete_account_btn); // Add implementation to confirm account deletion i.e. typing delete to confirm deletion in hidden TextEdit
//        back_btn = findViewById(R.id.my_account_back_btn);
//        apply_changes_btn = findViewById(R.id.apply_changes_btn);
//        email = findViewById(R.id.my_account_email);
//        testText = findViewById(R.id.testText);
//
//        Intent intent = getIntent();
//        if (intent != null) {
//            user = (User) getIntent().getParcelableExtra("UserInfoToEdit");
//            assert user != null;
//            email.setText(user.getEmail());
//            username.setText(user.getUsername());
//            id = Integer.toString(user.getId());
//        }
//
//        back_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent userIntent = getIntent();
//                User user = (User) userIntent.getParcelableExtra("UserInfoToEdit");
//                Intent intent = new Intent(MyAccountActivity.this, MainActivity.class);
//                intent.putExtra("UserInfoToStart", user);
//                startActivity(intent);
//            }
//        });
//
//        apply_changes_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                try {
//                    updateUser();
//                } catch (JSONException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//
//        //
//        delete_account_btn.setOnClickListener(v -> {
//            new AlertDialog.Builder(this)
//                    .setTitle("Delete account?")
//                    .setMessage("You will permanently delete your current user account. Confirm?")
//                    .setPositiveButton("Delete account", (dialogue, which) -> {
//                        try {
//                            deleteUser();
//                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
//                        }
//                    })
//                    .setNegativeButton("Cancel", (dialogue, which) -> dialogue.dismiss())
//                    .setIcon(android.R.drawable.ic_dialog_alert)
//                    .show();
//        });
//
//    }
//
//    /**
//     * Will confirm account deletion, and send DELETE http request when confirmed
//     */
//    private void deleteUser() throws JSONException {
//        String url = getString(R.string.base_url) + id;
//
//        StringRequest deleteReq = new StringRequest(
//                Request.Method.DELETE, url,
//                response -> Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show(),
//                error -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show()
//        );
//        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);
//
//        Intent intent = new Intent(MyAccountActivity.this, LoginActivity.class);
//        startActivity(intent);
//    }
//
//    /**
//     * Apply changed username by sending PUT http request, but must check if username is unique
//     */
//    private void updateUser() throws JSONException {
//
//        String newUsername = username.getText().toString().trim();
//
//        JSONObject body = new JSONObject();
//        try{
//            body.put("username", newUsername);
//            body.put("email", user.getEmail());
//            body.put("password", user.getPassword());
//            body.put("times_user_changed", user.getTimes_user_changed());
//            body.put("is_admin", user.getIs_Admin());
//        } catch (JSONException e) {
//            throw new RuntimeException(e);
//        }
//        String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/" + id;
//        //String url = "https://76d1e436-4ac8-4b19-a2a6-3149117dae71.mock.pstmn.io/user/17";
//        StringRequest putRequest = new StringRequest(
//                Request.Method.PUT,
//                url,
//                response -> {
//                    testText.setText("Response: " + response);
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
//                    /*
//                    Since we were running into issues between String Requests that would conflict with the
//                    JSON objects we were using, I found https://stackoverflow.com/questions/10267910/jsonexception-value-of-type-java-lang-string-cannot-be-converted-to-jsonobject
//                    which helped quite a bit with this.
//                     */
//                    JSONObject jsonBody = new JSONObject();
//                    jsonBody.put("username", newUsername);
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