package cs.mimicry.mimicryfrontend;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class SignupActivity extends AppCompatActivity {

    private EditText emailEdt; // Email edit text box
    private EditText usernameEdt; // Username edit text box
    private EditText passwordEdt; // Password edit text box
    private Button loginBtn; // Button to access login page

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_page);

        emailEdt.findViewById(R.id.signup_email_edt);
        usernameEdt.findViewById(R.id.signup_username_edt);
        passwordEdt.findViewById(R.id.signup_password_edt);









    }

    private void signupUser() throws JSONException {
        String email = emailEdt.getText().toString().trim();
        String username = emailEdt.getText().toString().trim();
        String password = emailEdt.getText().toString().trim();

        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Missing fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://01baaf9b-57f2-4f51-88e3-e70329965494.mock.pstmn.io/users";
        JSONObject jsonBody = new JSONObject();

        jsonBody.put("email", email);
        jsonBody.put("username", username);
        jsonBody.put("password", password);

    }
}
