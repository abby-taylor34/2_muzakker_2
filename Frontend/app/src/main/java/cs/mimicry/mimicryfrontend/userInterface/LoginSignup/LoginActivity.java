package cs.mimicry.mimicryfrontend.userInterface.LoginSignup;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.VolleySingleton;

/**
 * For the logging in and retreival of user data via the database
 */
public class LoginActivity extends AppCompatActivity {

    public UserModel userModelInfo;
    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable
    private boolean loggedIn;
    private TextView testText;

    /**
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_login_page);            // link to Login activity XML

            /* initialize UI elements */
            usernameEditText = findViewById(R.id.login_username_edt);
            passwordEditText = findViewById(R.id.login_password_edt);
            loginButton = findViewById(R.id.login_login_btn);    // link to login button in the Login activity XML
            signupButton = findViewById(R.id.login_signup_btn);  // link to signup button in the Login activity XML
            testText = findViewById(R.id.testText);

            loginButton.setOnClickListener(new View.OnClickListener() {
                /**
                 * Calls to the loginUser method in order to get the HTTP call for the user
                 * @param v The view that was clicked.
                 */
                @Override
                public void onClick(View v) {
                    try {
                        loginUser();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }
            });

            signupButton.setOnClickListener(new View.OnClickListener() {
                /**
                 * Sets the view to SignUpActivity
                 * @param v The view that was clicked.
                 */
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                        startActivity(intent);
                    }
            });
    }

    /**
     * Gets the user info via a HTTP Request  and passes those into a parcelable known as User
     * @throws JSONException
     */
    void loginUser() throws JSONException {
        //String email = .getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();


        // To check if the user is missing fields for signup
        if (/*email.isEmpty() ||*/ username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Missing fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://coms-3090-035.class.las.iastate.edu:8080" + "/user/byUser/" + username;
        JsonObjectRequest stringRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    //handling the successful JSON object response here
                    try {
                        String checkUser = response.getString("username");
                        String checkPass = response.getString("password");
                        String email = response.getString("email");
                        int id = response.getInt("id");
                        int times_user_changes = response.getInt("times_user_changes");
                        String isAdmin = response.optString("type");
                        boolean isAdminBool = false;
                        if (isAdmin.equals("ADMIN")) {
                            isAdminBool = true;
                        }
                        if(checkUser.equals(username)){
                            if(checkPass.equals(password)){
                                updateUserStatus(id);
                                userModelInfo = new UserModel(id, username, email, password, times_user_changes, isAdminBool, "");
                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                intent.putExtra("UserInfoToStart", userModelInfo);
                                startActivity(intent);
                            } else {
                                testText.setText("Error, password incorrect");
                            }
                        } else {
                            testText.setText("Error, username not found");
                        }



                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
            // Handle errors that occur due to Volley
            testText.setText("Error: " + error.getMessage());
            Log.e("Volley", "Error: " + error.getMessage());
        });
        Volley.newRequestQueue(this).add(stringRequest);

    }


    /**
     * Called when user successfully logs in, updates user status to online with a successful login
     * @param playerId
     */
    private void updateUserStatus(int playerId) {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/profiles/player/"
                + playerId + "/activity-status?status=ONLINE";

        StringRequest putRequest = new StringRequest(
                Request.Method.PUT,
                url,
                response -> {
                    Log.d("StatusUpdate", "Status updated to: online");
                },
                error -> {
                    Log.e("StatusUpdate", "Error updating status: " + error.toString());
                }
        ) {
            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";  // Not required but clean
            }
        };

        VolleySingleton.getInstance(this).addToRequestQueue(putRequest);
    }

}