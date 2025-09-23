package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable
    private String username_login;      // username entered from SignupActivity
    private String password_login;      // password entered from SignupActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);            // link to Login activity XML

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.login_username_edt);
        passwordEditText = findViewById(R.id.login_password_edt);
        loginButton = findViewById(R.id.login_login_btn);    // link to login button in the Login activity XML
        signupButton = findViewById(R.id.login_signup_btn);  // link to signup button in the Login activity XML

        /*
        get username and password information from SignupActivity
         */
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            username_login = extras.getString("finalUsername");
            password_login = extras.getString("finalPassword");
        }

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();

                /*
                confirm if username/password from LoginActivity match username/password from SignupActivity
                 */
                if (username.equals(username_login) && password.equals(password_login)) { // match, return to MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("USERNAME", username_login);  // key-value to pass to the MainActivity
                    intent.putExtra("PASSWORD", password_login);  // key-value to pass to the MainActivity
                    startActivity(intent);  // go to MainActivity with the key-value data
                } else { // no match, cannot login
                    Toast.makeText(getApplicationContext(), "Cannot login", Toast.LENGTH_LONG).show();
                }



            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);  // go to SignupActivity
            }
        });
    }
}