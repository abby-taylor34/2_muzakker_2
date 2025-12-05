package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo.LobbyWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.GameWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

/**
 * This is the activity that holds the game info
 */
public class GameActivity extends AppCompatActivity{
    private static Context gameContext;
    private static final String WS_URL = "ws://coms-3090-035.class.las.iastate.edu:8080/ws/game";
    public static int GAME_WIDTH;
    public static int GAME_HEIGHT;

    public static UserModel userModel;

    private GameWebSocketManager webSocketManager;
    private Long gameId;
    private int lobbyCode;


    /**
     * Creates and initializes things like the websocket listener and the gameContext.
     * Allows us to also retain screen size
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(new GamePanel(this));

        GameWebSocketManager.getInstance().setGameWebSocketListener(this);

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;


        //Establish WebSocket connection and set listener
        //So we have to set the direct listener to a certain activity
        //WebSocketManager.getInstance().connectMultiplayerWebSocket(webSocketURL);

    }

    /**
     * Quits the game, never used lol
     *
     * @param keyCode The value in event.getKeyCode().
     * @param event Description of the key event.
     *
     * @return
     */
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_Q) { //Press Q to quit
            Intent intent = new Intent(GameActivity.this, MainActivity.class);
            startActivity(intent);  // go to MainActivity with the key-value data
            return true;
        }
        return onKeyUp(keyCode, event);
    }

    /**
     * gets us the contxt variable for the game
     * @return
     */
    public static Context getGameContext(){
        return gameContext;
    }
}