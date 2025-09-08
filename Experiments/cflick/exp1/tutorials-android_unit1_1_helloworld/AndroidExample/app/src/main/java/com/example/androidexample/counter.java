package com.example.androidexample;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class counter extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_counter);

        String[] hellos = {"TA", "friends", "world", "there", "guys", "gals", "fellas", "senor", "people", "hello!", ",whatcha up to"}; //11 variable
        Random rand = new Random();

        Button backButton = findViewById(R.id.counter_go_back);
        Button counterButton = findViewById(R.id.counter_increment);
        TextView counterText = findViewById(R.id.counter_number);
        TextView helloText = findViewById(R.id.counter_hello_text);

        Integer[] count = {0};

        counterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                count[0]++;
                String textInButton = "hellos: "  + count[0].toString();
                String textInDisplay = "Hello " + hellos[rand.nextInt(11)] + "!";
                counterText.setText(textInButton);
                helloText.setText(textInDisplay);
            }
        });


        backButton.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View view) {
                startActivity(new Intent(view.getContext(), MainActivity.class));
            }
        });



    }
}