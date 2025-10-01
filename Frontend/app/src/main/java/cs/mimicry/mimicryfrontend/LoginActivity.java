package cs.mimicry.mimicryfrontend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_login_page);            // link to Login activity XML

            /* initialize UI elements */
            usernameEditText = findViewById(R.id.login_username_edt);
            passwordEditText = findViewById(R.id.login_password_edt);
            loginButton = findViewById(R.id.login_login_btn);    // link to login button in the Login activity XML
            signupButton = findViewById(R.id.login_signup_btn);  // link to signup button in the Login activity XML

            signupButton.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                    startActivity(intent);
                }
            });

            /* click listener on login button pressed */
            loginButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    /* grab strings from user inputs */
                    //String username = usernameEditText.getText().toString();
                    //String password = passwordEditText.getText().toString();

                    /* when login button is pressed, use intent to switch to Login Activity */
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    //intent.putExtra("USERNAME", username);  // key-value to pass to the MainActivity
                    //intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
                    startActivity(intent);  // go to GameActivity with the key-value data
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
    }