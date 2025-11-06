package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.WebSocketListener;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.WebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

<<<<<<< HEAD
public class GameActivity extends AppCompatActivity {
=======
public class GameActivity extends AppCompatActivity implements WebSocketListener {
    private static Context gameContext;
>>>>>>> abcf3030 (Continued start of websocket functionality)

    private String username;

    private String password;

    private String usernameText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
<<<<<<< HEAD
=======

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;

        String webSocketURL = "";

        //Establish WebSocket connection and set listener
        //So we have to set the direct listener to a certain activity
        WebSocketManager.getInstance().connectMultiplayerWebSocket(webSocketURL);
        WebSocketManager.getInstance().setMultiplayerWebSocketListener(GameActivity.this);

>>>>>>> abcf3030 (Continued start of websocket functionality)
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

<<<<<<< HEAD
=======
    public static Context getGameContext(){
        return gameContext;
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {

    }

    @Override
    public void onWebSocketMessage(String message) {

    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {

    }

    @Override
    public void onWebSocketError(Exception ex) {

    }
>>>>>>> abcf3030 (Continued start of websocket functionality)
}