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

public class GameActivity extends AppCompatActivity{
    private static Context gameContext;

    public static int GAME_WIDTH;
    public static int GAME_HEIGHT;

    public static User user;

    private WebSocketManager webSocketManager;
    private Long gameId;
    private int lobbyCode;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;

        //Intent userIntent = getIntent();
        //user = (User) userIntent.getParcelableExtra("UserInfoToEdit");
        //The following two lines are just for  testing and will need to be removed
        user = new User(0, "cole", "hello@gmail.com", "123", 0, false, "");
        //user.setWebSocketURL("lobby/join"); LIKELY UNNECESSARY
        //gameId = getIntent().getLongExtra("gameId", -1L);
        //lobbyCode = getIntent().getIntExtra("lobbyCode", -1);
        String websocketUrl = "ws://10.0.2.2:8080/ws/app/lobby/join" ; // NEED TO CHECK THIS CALLS
        //System.out.println(websocketUrl);
        webSocketManager = WebSocketManager.initialize(websocketUrl);

        //String webSocketURL = "ws://localhost:8080/" + user.getWebSocketURL();
        //System.out.println(webSocketURL);

        GameConstants.CurrentPlayer.currentPlayerID = user.getId();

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
}