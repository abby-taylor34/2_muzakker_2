package com.example.androidexample;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class Inventory extends AppCompatActivity {

    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inventory);
        /*
        Displaying all buttons, images, and textviews in inventory.xml
         */
        Button backButton = findViewById(R.id.back);
        Button addGold = findViewById(R.id.addGold);
        Button minusGold = findViewById(R.id.minusGold);
        Button addSword = findViewById(R.id.addSword);
        Button minusSword = findViewById(R.id.minusSword);
        TextView inventoryText = findViewById(R.id.inventoryText);
        TextView goldCount = findViewById(R.id.goldCount);
        TextView swordCount = findViewById(R.id.swordCount);
        ImageView goldbar = findViewById(R.id.goldbars);
        ImageView sword = findViewById(R.id.sword);

        /*
        counters to track amount of gold bars and swords
         */
        Integer[] goldCounter = {0};
        Integer[] swordCounter = {0};

        /*
        Buttons for interaction
         */
        backButton.setOnClickListener(new View.OnClickListener(){ // return to MainActivity

            @Override
            public void onClick(View v) {
                startActivity(new Intent(v.getContext(), MainActivity.class));
            }
        });

        addGold.setOnClickListener(new View.OnClickListener(){ // button to add gold

            @Override
            public void onClick(View v) {
                goldCounter[0]++;
                goldCount.setText(goldCounter[0].toString());
            }
        });

        minusGold.setOnClickListener(new View.OnClickListener(){ // button to remove gold

            @Override
            public void onClick(View v) {
                goldCounter[0]--;
                goldCount.setText(goldCounter[0].toString());
            }
        });

        addSword.setOnClickListener(new View.OnClickListener(){ // button to add sword

            @Override
            public void onClick(View v) {
                swordCounter[0]++;
                swordCount.setText(swordCounter[0].toString());
            }
        });

        minusSword.setOnClickListener(new View.OnClickListener(){ // button to remove sword

            @Override
            public void onClick(View v) {
                swordCounter[0]--;
                swordCount.setText(swordCounter[0].toString());
            }
        });

    }
}
