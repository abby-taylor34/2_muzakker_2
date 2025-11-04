package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.backendInfo.User;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.WebSocketListener;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.WebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

public class GameActivity extends AppCompatActivity implements WebSocketListener {
    private static Context gameContext;

    public static int GAME_WIDTH;
    public static int GAME_HEIGHT;

    public User user;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;

        String webSocketURL = "";

        //Intent userIntent = getIntent();
        //user = (User) userIntent.getParcelableExtra("UserInfoToEdit");

        //GameConstants.CurrentPlayer.currentPlayerID = user.getId();

        //Establish WebSocket connection and set listener
        //So we have to set the direct listener to a certain activity
        //WebSocketManager.getInstance().connectMultiplayerWebSocket(webSocketURL);
        //WebSocketManager.getInstance().setMultiplayerWebSocketListener(GameActivity.this);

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
}