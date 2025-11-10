//package cs.mimicry.mimicryfrontend.userInterface;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.android.volley.Request;
//import com.android.volley.toolbox.JsonObjectRequest;
//import com.android.volley.toolbox.StringRequest;
//import com.android.volley.toolbox.Volley;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.io.UnsupportedEncodingException;
//import java.nio.charset.StandardCharsets;
//
//import cs.mimicry.mimicryfrontend.R;
//import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;
//
///**
// * @author Corbyn Huynh
// * This activity allows for the client to create a user in our backend.
// */
//public class SignupActivity extends AppCompatActivity {
//
//    private EditText emailEdt; // Email edit text box
//    private EditText usernameEdt; // Username edit text box
//    private EditText passwordEdt; // Password edit text box
//    private Button loginBtn; // Button to access login page
//    private Button signupBtn; // Button to signup after all parameters are filled
//
//    protected void onCreate(Bundle savedInstanceState) {
//
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_signup_page);
//
//        /*
//        Initialize UI elements
//         */
//        emailEdt = findViewById(R.id.signup_email_edt);
//        usernameEdt = findViewById(R.id.signup_username_edt);
//        passwordEdt = findViewById(R.id.signup_password_edt);
//        loginBtn = findViewById(R.id.signup_login_btn);
//        signupBtn = findViewById(R.id.signup_signup_btn);
//
//        // Button to request user creation
//        signupBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                try {
//                    signupUser();
//                } catch (JSONException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//
//        // button to go to login screen
//        loginBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
//                startActivity(intent);
//            }
//        });
//    }
//
//    /**
//     * Sends http POST request to backend to create a user. Will display toast message if there is an error,
//     * or will send user to login if login was successful.
//     * @throws JSONException
//     */
//    private void signupUser() throws JSONException {
//        String email = emailEdt.getText().toString().trim();
//        String username = usernameEdt.getText().toString().trim();
//        String password = passwordEdt.getText().toString().trim();
//
//        // To check if the user is missing fields for signup
//        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
//            Toast.makeText(this, "Missing fields", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        String url = getString(R.string.base_url) + "/user";
//        JSONObject jsonBody = new JSONObject(); // create JSONObject for POST request
//
//        // adding key value pairs to jsonBody (email, username, password)
//        jsonBody.put("username", username);
//        jsonBody.put("email", email);
//        jsonBody.put("password", password);
//
//        StringRequest request = new StringRequest(Request.Method.POST, url,
//                response -> {
//                Toast.makeText(getApplicationContext(), "Success: " + response, Toast.LENGTH_SHORT).show();
//                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
//                startActivity(intent);
//                },
//                error -> {
//                    String message;
//                    if (error.networkResponse != null) {
//                        int statusCode = error.networkResponse.statusCode;
//                        try {
//                            String responseBody = new String(error.networkResponse.data, "utf-8");
//                            if (statusCode == 400) {
//                                if (responseBody.contains("username_exists")) {
//                                    message = "Username already exists.";
//                                } else if (responseBody.contains("email_exists")) {
//                                    message = "Email already exists.";
//                                } else {
//                                    message = responseBody;
//                                }
//                            } else {
//                                message = "Error " + statusCode + ": " + responseBody;
//                            }
//                        } catch (UnsupportedEncodingException e) {
//                            message = "Error " + statusCode;
//                        }
//                    } else {
//                        message = error.toString();
//                    }
//                    Toast.makeText(SignupActivity.this, "Signup failed: " + message, Toast.LENGTH_SHORT).show();
//
//                })
//        {
//            @Override
//            public byte[] getBody() {
//                return jsonBody.toString().getBytes(StandardCharsets.UTF_8);
//            }
//            @Override
//            public String getBodyContentType() {
//                return "application/json; charset=utf-8";
//            }
//        };
//        VolleySingleton.getInstance(this).addToRequestQueue(request);
//    }
//}
