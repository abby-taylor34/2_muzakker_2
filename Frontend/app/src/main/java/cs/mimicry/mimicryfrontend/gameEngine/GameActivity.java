package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.net.URI;

import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.ReceivePlayersInfo;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.UserModel;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.GameWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

/**
 * This is the activity that holds the game info
 */
public class GameActivity extends AppCompatActivity {
    private static final String TAG = "GameActivity";
    private static Context gameContext;

    public static int GAME_WIDTH;
    public static int GAME_HEIGHT;

    public static UserModel userModel;

    private GameWebSocketManager webSocketManager;
    private ReceivePlayersInfo receivePlayersInfo;
    private Long userId;
    private Long gameId;
    private int lobbyCode;
    private GamePanel gamePanel;

    /**
     * Creates and initializes things like the websocket listener and the gameContext.
     * Allows us to also retain screen size
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Get from intent or your user session
        Intent intent = getIntent();
        userModel = intent.getParcelableExtra("user");
        userId = (long) userModel.getId();
        gameId = getIntent().getLongExtra("gameId", -1L);

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;

        // Create GamePanel first
        gamePanel = new GamePanel(this, userId, gameId);

        // Create the listener with callbacks
        receivePlayersInfo = new ReceivePlayersInfo(userId, new ReceivePlayersInfo.PlayerUpdateCallback() {
            @Override
            public void onPlayerPositionUpdate(Long userId, float x, float y, int direction) {
                Log.d(TAG, "Player " + userId + " position update: (" + x + ", " + y + ")");
                // Update GamePanel with other player positions
                if (gamePanel != null) {
                    gamePanel.updateOtherPlayerPosition(userId, x, y, direction);
                }
            }

            @Override
            public void onPlayerJoined(Long userId, String username) {
                Log.d(TAG, "Player " + userId + " (" + username + ") joined");
                if (gamePanel != null) {
                    gamePanel.addOtherPlayer(userId, username);
                }
            }

            @Override
            public void onPlayerLeft(Long userId) {
                Log.d(TAG, "Player " + userId + " left");
                if (gamePanel != null) {
                    gamePanel.removeOtherPlayer(userId);
                }
            }

            @Override
            public void onGameStarted() {
                Log.d(TAG, "Game started!");
                // You can update UI or game state here
            }

            @Override
            public void onGameEnded(String winnerId, JSONArray finalScores) {
                Log.d(TAG, "Game ended. Winner: " + winnerId);
                // Handle game ending - show results, navigate to results screen, etc.
            }

            @Override
            public void onTickUpdate(JSONArray players) {
                // Handle regular tick updates with all player data
                if (gamePanel != null) {
                    gamePanel.updateAllPlayers(players);
                }
            }

            @Override
            public void onMonsterKilled(Long playerId, String monsterId, int xp) {
                Log.d(TAG, "Monster " + monsterId + " killed by player " + playerId);
                // Update game state - remove monster, show effects, etc.
            }

            @Override
            public void onMonsterDamaged(Long playerId, String monsterId, int damage, int health) {
                Log.d(TAG, "Monster " + monsterId + " damaged. Health: " + health);
                // Update monster health display
            }

            @Override
            public void onChestOpened(Long playerId, String chestId, int xp, boolean mainChest) {
                Log.d(TAG, "Chest " + chestId + " opened by player " + playerId);
                // Update game state - mark chest as opened, show effects, etc.
            }
        });

        // Set the listener on the WebSocket manager
        GameWebSocketManager.getInstance().setGameWebSocketListener(receivePlayersInfo);

        // Connect WebSocket
        URI serverUri = URI.create("ws://coms-3090-035.class.las.iastate.edu:8080/ws/game");
        GameWebSocketManager.getInstance().connectWebSocket(serverUri);

        setContentView(gamePanel);
    }

    /**
     * Quits the game
     *
     * @param keyCode The value in event.getKeyCode().
     * @param event Description of the key event.
     */
    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_Q) {
            Intent intent = new Intent(GameActivity.this, MainActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    /**
     * Gets the context variable for the game
     */
    public static Context getGameContext() {
        return gameContext;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up WebSocket connection
        if (receivePlayersInfo != null) {
            receivePlayersInfo.cleanup();
        }
        GameWebSocketManager.disconnectWebSocket();
    }
}