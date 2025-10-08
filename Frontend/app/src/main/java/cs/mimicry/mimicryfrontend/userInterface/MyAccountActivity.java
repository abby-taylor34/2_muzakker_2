package cs.mimicry.mimicryfrontend.userInterface;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.backendInfo.VolleySingleton;

public class MyAccountActivity extends AppCompatActivity {

    private TextView username;
    private Button delete_account_btn;
    private Button back_btn;
    private Button apply_changes_btn;
    private TextView email;
    private String id;
    private TextView testText;


    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);

        /*
        Initialize UI elements
         */
        username = findViewById(R.id.my_account_username);
        delete_account_btn = findViewById(R.id.delete_account_btn); // Add implementation to confirm account deletion i.e. typing delete to confirm deletion in hidden TextEdit
        back_btn = findViewById(R.id.my_account_back_btn);
        apply_changes_btn = findViewById(R.id.apply_changes_btn);
        email = findViewById(R.id.my_account_email);
        testText = findViewById(R.id.testText);

        Intent intent = getIntent();
        if (intent != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                User user = getIntent().getParcelableExtra("UserInfoToEdit", User.class);
                assert user != null;
                email.setText(user.getEmail());
                username.setText(user.getUsername());
                id = Integer.toString(user.getId());
            }
        }

        // Here we would probably grab the client's username from backend to setText() for username variable

        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MyAccountActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        apply_changes_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyChanges();
            }
        });

        delete_account_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    deleteUser();
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

    }

    /**
     * Will confirm account deletion, and send DELETE http request when confirmed
     */
    private void deleteUser() throws JSONException {
        String url = "http://coms-3090-035.class.las.iastate.edu:8080/user/" + id;

        StringRequest deleteReq = new StringRequest(
          Request.Method.DELETE, url,
          response -> Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show(),
          error -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show()
        );
        VolleySingleton.getInstance(this).addToRequestQueue(deleteReq);

        Intent intent = new Intent(MyAccountActivity.this, LoginActivity.class);
        startActivity(intent);
    }

    /**
     * Apply changed username by sending PUT http request, but must check if username is unique
     */
    private void applyChanges() {

    }
}
