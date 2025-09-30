package cs.mimicry.mimicryfrontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {


    public static final String URL_STRING_REQ = "https://9b874784-8496-409d-8dbb-e71eceee482a.mock.pstmn.io/users/1";

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable

    private TextView msgResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_login_page);            // link to Login activity XML

            /* initialize UI elements */
            usernameEditText = findViewById(R.id.login_username_edt);
            passwordEditText = findViewById(R.id.login_password_edt);
            loginButton = findViewById(R.id.login_login_btn);    // link to login button in the Login activity XML
            signupButton = findViewById(R.id.login_signup_btn);  // link to signup button in the Login activity XML
            msgResponse = findViewById(R.id.message_response);

            /* click listener on login button pressed */
            loginButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try{
                        // fields should match the attributes of the User Object at:
                        // https://git.las.iastate.edu/cs309/tutorials/-/blob/springboot_unit2_1_onetoone/springboot_example/src/main/java/onetoone/Users/User.java
                        JSONObject jsonBody = new JSONObject();
                        jsonBody.put("name", "MY NAME");
                        jsonBody.put("password", 1);
                        jsonBody.put("is_online", true);
                        makeStringReqWithBody(jsonBody);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    /* grab strings from user inputs */
                    //String username = usernameEditText.getText().toString();
                    //String password = passwordEditText.getText().toString();

                    /* when login button is pressed, use intent to switch to Login Activity */
                    //Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    //intent.putExtra("USERNAME", username);  // key-value to pass to the MainActivity
                    //intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
                    //startActivity(intent);  // go to GameActivity with the key-value data
                }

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
            });
        }
    private void makeStringReqWithBody(JSONObject jsonBody) {
        final String mRequestBody = jsonBody.toString();

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                URL_STRING_REQ,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle the successful response here
                        Log.d("Volley Response", response);
                        msgResponse.setText(response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle any errors that occur during the request
                        Log.e("Volley Error", error.toString());
                        msgResponse.setText(error.toString());
                    }
                }
        ) {

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public byte[] getBody() throws AuthFailureError {
                try {
                    return mRequestBody == null ? null : mRequestBody.getBytes("utf-8");
                } catch (UnsupportedEncodingException uee) {
                    VolleyLog.d("Unsupported Encoding while trying to get the bytes of %s using %s", mRequestBody, "utf-8");
                    return null;
                }
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
//                params.put("param1", "value1");
//                params.put("param2", "value2");
                return params;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }
    }