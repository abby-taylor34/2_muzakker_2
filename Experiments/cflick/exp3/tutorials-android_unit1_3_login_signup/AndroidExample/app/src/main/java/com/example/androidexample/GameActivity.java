package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GameActivity extends AppCompatActivity {

    private String username;

    private String password;

    private String usernameText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.game_view);
        setContentView(new GamePanel(this));


        Bundle extras = getIntent().getExtras();
        if(extras == null) {
             System.out.println("Hello we don't know who you are I guess");
        } else {
            usernameText = extras.getString("USERNAME");
            System.out.println("Hello there " + usernameText + "!");
        }

    }

    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_Q) { //Press Q to quit
            Intent intent = new Intent(GameActivity.this, MainActivity.class);
            intent.putExtra("USERNAME", usernameText);  // key-value to pass to the MainActivity
            //intent.putExtra("PASSWORD", password);  // key-value to pass to the MainActivity
            startActivity(intent);  // go to MainActivity with the key-value data
            return true;
        }
        return onKeyUp(keyCode, event);
    }

}