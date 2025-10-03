package cs.mimicry.mimicryfrontend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MyAccountActivity extends AppCompatActivity {

    private TextView username;
    private Button delete_account_btn;
    private Button change_username_btn;
    private Button back_btn;
    private Button apply_changes_btn;
    private TextView email;


    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);

        /*
        Initialize UI elements
         */
        username = findViewById(R.id.my_account_username);
        delete_account_btn = findViewById(R.id.delete_account_btn); // Add implementation to confirm account deletion i.e. typing delete to confirm deletion in hidden TextEdit
        change_username_btn = findViewById(R.id.change_username_btn);
        back_btn = findViewById(R.id.my_account_back_btn);
        apply_changes_btn = findViewById(R.id.apply_changes_btn);
        email = findViewById(R.id.my_account_email);

        // Here we would probably grab the client's username from backend to setText() for username variable

        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MyAccountActivity.this, MainActivity.class);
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
                deleteUser();
            }
        });

    }

    /**
     * Will confirm account deletion, and send DELETE http request when confirmed
     */
    private void deleteUser() {

    }

    /**
     * Apply changed username by sending PUT http request, but must check if username is unique
     */
    private void applyChanges() {

    }
}
