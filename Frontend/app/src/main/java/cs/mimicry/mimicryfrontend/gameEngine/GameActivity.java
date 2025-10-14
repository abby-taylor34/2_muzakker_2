package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

public class GameActivity extends AppCompatActivity {
    private static Context gameContext;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        gameContext = this;

        setContentView(new GamePanel(this));

    }

    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_Q) { //Press Q to quit
            Intent intent = new Intent(GameActivity.this, MainActivity.class);
            startActivity(intent);  // go to MainActivity with the key-value data
            return true;
        }
        return onKeyUp(keyCode, event);
    }

    public static Context getGameContext(){
        return gameContext;
    }

}