package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

public class CounterActivity extends AppCompatActivity implements Runnable {

    private TextView numberTxt; // define number textview variable
    private Button increaseBtn; // define increase button variable
    private Button upgradeBtn; // define upgrade button variable
    private Button backBtn;     // define back button variable

    private boolean win = false;

    private Thread gameThread = new Thread(this);

    private Integer[] counter = {90};    // counter variable
    private int counterIncrement = 0; //addition per second

    private int seconds = 0; //Counts number of seconds till win

    private String winner = "You Win!";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_counter);
        gameThread.start();

        /* initialize UI elements */
        numberTxt = findViewById(R.id.number);
        increaseBtn = findViewById(R.id.counter_increase_btn);
        upgradeBtn = findViewById(R.id.counter_upgrade_btn);
        backBtn = findViewById(R.id.counter_back_btn);

        /* when increase btn is pressed, counter++, reset number textview */
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!win) {
                    counter[0]++;
                    displayCount(counter);
                }
            }
        });

        /* when decrease btn is pressed, counter--, reset number textview */
        upgradeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (counter[0] > 10 && !win) {
                    counter[0] = counter[0] - 10;
                    counterIncrement++;
                    String upgradeBtnText = "upgrades + " + counterIncrement;
                    upgradeBtn.setText(upgradeBtnText);
                    displayCount(counter);
                }
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CounterActivity.this, MainActivity.class);
                intent.putExtra("NUM", String.valueOf(seconds));  // key-value to pass to the MainActivity
                startActivity(intent);
            }
        });

    }

    @Override
    public void run() {
        long lastSecondCheck = System.currentTimeMillis();
        try {
            while (!win) {
                long now = System.currentTimeMillis();
                if (now - lastSecondCheck >= 1000) { //1 second has passed
                    seconds++;
                    lastSecondCheck += 1000;
                    counter[0] += counterIncrement;
                    displayCount(counter);
                    //System.out.println(second);
                    winCheck(counter);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void displayCount(Integer[] counter) {
        if (!win) {
            numberTxt.setText(String.valueOf(counter[0]));
        }

    }

    public void winCheck(Integer[] counter) {
        if (counter[0] >= 100) {
            win = true;
            displayWin();
        }
    }

    public void displayWin() {
        runOnUiThread(() -> numberTxt.setTextSize(100F));
        runOnUiThread(() -> numberTxt.setText(winner));
    }
}