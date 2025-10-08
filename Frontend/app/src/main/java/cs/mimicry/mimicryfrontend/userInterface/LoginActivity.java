package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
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
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class LoginActivity extends AppCompatActivity {


    public static final String URL_STRING_REQ = "https://9b874784-8496-409d-8dbb-e71eceee482a.mock.pstmn.io/users/1";
    public static final String URL_JSON_OBJECT = "hello idk how this works lol";
    public User userInfo;

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable

    //private String checkUser;
    private String checkPass;

    private boolean loggedIn;


    private TextView testText;

//    private TextView msgResponse_1;
//    private TextView msgResponse_2;
//    private TextView msgResponse_3;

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
                @Override
                public void onClick(View v) {
                    try {
                        loginUser();
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }
            });

                /*
                Initialize UI elements
                 */

            signupButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                        startActivity(intent);
                    }
                });


            /* click listener on login button pressed */

//                boolean onKeyUp(int keyCode, KeyEvent event) { // go to canvas when enter key is pressed
//                    String username = usernameEditText.getText().toString();
//                    String password = passwordEditText.getText().toString();
//                    if (keyCode == KeyEvent.KEYCODE_ENTER) {
//                        Intent intent = new Intent(LoginPage.this, GameActivity.class);
//                        intent.putExtra("USERNAME", username);  // key-value to pass to the MainActivity
//                        intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
//                        startActivity(intent);  // go to MainActivity with the key-value data
//                        return true;
//                    }
//                    return onKeyUp(keyCode, event);
//                }
    }
    void loginUser() throws JSONException {
        //String email = .getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();


        // To check if the user is missing fields for signup
        if (/*email.isEmpty() ||*/ username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Missing fields", Toast.LENGTH_SHORT).show();
            return;
        }

        //String url = "https://76d1e436-4ac8-4b19-a2a6-3149117dae71.mock.pstmn.io/byUser/" + username; // current postman mock server url for POST
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/byUser/" + username;
        //String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/14";
        //JSONObject jsonBody = new JSONObject(); // create JSONObject for POST request

        // adding key value pairs to jsonBody (email, username, password)
        //jsonBody.put("email", email);

        //JSONObject jsonBody = new JSONObject();;
        //User user = new User(username, password, url);
        JsonObjectRequest stringRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        //handling the successful JSON object response here
                        try {
                            testText.setText("hello");
                            String checkUser = response.getString("username");
                            String checkPass = response.getString("password");
                            String email = response.getString("email");
                            int id = response.getInt("id");
                            int times_user_changes = response.getInt("times_user_changes");
                            boolean is_admin = response.getBoolean("is_admin");
                            testText.setText(checkPass);
                            if(checkUser.equals(username)){
                                if(checkPass.equals(password)){
                                    userInfo = new User(id, username, email, password, times_user_changes, is_admin);
                                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                    intent.putExtra("UserInfoToStart", userInfo);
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