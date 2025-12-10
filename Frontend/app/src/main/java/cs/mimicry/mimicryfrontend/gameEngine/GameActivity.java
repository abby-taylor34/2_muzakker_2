package cs.mimicry.mimicryfrontend.gameEngine;

import static androidx.core.content.ContextCompat.startActivity;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;

import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.ReceivePlayersInfo;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsWebSocketManager;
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
    private GamePanel gamePanel;
    private boolean gameIdReceived = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //Get user info and gameId from intent
        Intent intent = getIntent();
        userModel = intent.getParcelableExtra("user");
        userId = (long) userModel.getId();

        //Try to get gameId from intent (if passed from lobby)
        gameId = getIntent().getLongExtra("gameId", -1L);

        gameContext = this;

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);

        GAME_WIDTH = dm.widthPixels;
        GAME_HEIGHT = dm.heightPixels;

        //Create GamePanel (but don't fully initialize until we have gameId)
        gamePanel = new GamePanel(this, userId, gameId);

        //Create the listener with callbacks
        receivePlayersInfo = new ReceivePlayersInfo(userId, new ReceivePlayersInfo.PlayerUpdateCallback() {
            @Override
            public void onPlayerPositionUpdate(Long userId, float x, float y, int direction) {
                //Log.d(TAG, "Player " + userId + " position update: (" + x + ", " + y + ")");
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
                gameIdReceived = true;
            }

            @Override
            public void onGameEnded(String winnerId, JSONArray finalScores) {
                Log.d(TAG, "Game ended. Winner: " + winnerId);
                //Navigate to results screen or back to lobby
                runOnUiThread(() -> {
                    //Show game results
                    Intent intent = new Intent(GameActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onTickUpdate(JSONArray players) {
                if (gamePanel != null && gameIdReceived) {
                    gamePanel.updateAllPlayers(players);
                }
            }

            @Override
            public void onMonsterKilled(Long playerId, String monsterId, int xp) {
                Log.d(TAG, "Monster " + monsterId + " killed by player " + playerId);
            }

            @Override
            public void onMonsterDamaged(Long playerId, String monsterId, int damage, int health) {
                Log.d(TAG, "Monster " + monsterId + " damaged. Health: " + health);
            }

            @Override
            public void onChestOpened(Long playerId, String chestId, int xp, boolean mainChest) {
                Log.d(TAG, "Chest " + chestId + " opened by player " + playerId);
            }
            @Override
            public void onPlayerAttack(Long attackerId, Long targetId) {
                runOnUiThread(() -> {
                    if (gamePanel != null) {
                        gamePanel.handleOtherPlayerAttack(attackerId, targetId);
                    }
                });
            }

            @Override
            public void onPlayerAttackMiss(Long attackerId, Long targetId) {
                runOnUiThread(() -> {
                    if (gamePanel != null) {
                        gamePanel.handlePlayerAttackMiss(attackerId, targetId);
                    }
                });
            }

            @Override
            public void onPlayerDamaged(Long attackerId, Long targetId, int damage, int remainingHp) {
                runOnUiThread(() -> {
                    if (gamePanel != null) {
                        gamePanel.handlePlayerDamaged(attackerId, targetId, damage, remainingHp);
                    }
                });
            }

            @Override
            public void onPlayerKilled(Long attackerId, Long targetId, int xpGained) {
                runOnUiThread(() -> {
                    if (gamePanel != null) {
                        gamePanel.handlePlayerKilled(attackerId, targetId, xpGained);
                    }
                });
            }


        });

        //Set the listener on the WebSocket manager
        GameWebSocketManager.getInstance().setGameWebSocketListener(receivePlayersInfo);

        //Connect WebSocket
        connectToGame();

        setContentView(gamePanel);
    }
    /**
     * Connects to the game WebSocket.
     * If gameId is not set, we'll wait for the backend to send it.
     */
    private void connectToGame() {
        if (gameId != null && gameId != -1L) {
            //We have a gameId, connect normally
            Log.d(TAG, "Connecting to game with gameId: " + gameId);
            URI serverUri = URI.create("ws://coms-3090-035.class.las.iastate.edu:8080/ws/game");
            GameWebSocketManager.getInstance().connectWebSocket(serverUri);
        } else {
            //No gameId yet - we need to get it from the backend
            Log.d(TAG, "No gameId provided, will wait for backend to send it");

            URI serverUri = URI.create("ws://coms-3090-035.class.las.iastate.edu:8080/ws/game");
            GameWebSocketManager.getInstance().connectWebSocket(serverUri);

            //The backend should send us a message with our gameId
            //You'll need to handle this in ReceivePlayersInfo
        }
    }

    /**
     * Call this method once you receive the gameId from the backend
     */
    public void onGameIdReceived(Long receivedGameId) {
        this.gameId = receivedGameId;
        this.gameIdReceived = true;

        Log.d(TAG, "GameId received and set: " + gameId);
    }

    public static void showAlert() {
        new AlertDialog.Builder(GameActivity.getGameContext())
                .setTitle("Leave Game?")
                .setMessage("Are you sure you want to leave the game and return to the main menu?")
                .setPositiveButton("Leave", (dialog, which) -> {
                    // Get the context as GameActivity to properly finish it
                    Context context = GameActivity.getGameContext();
                    if (context instanceof GameActivity) {
                        GameActivity activity = (GameActivity) context;

                        // Disconnect WebSocket
                        GameWebSocketManager.disconnectWebSocket();

                        // Navigate to MainActivity
                        Intent intent = new Intent(activity, MainActivity.class);
                        intent.putExtra("UserInfoToStart", userModel);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(intent);
                        activity.finish();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_Q) {
            Intent intent = new Intent(GameActivity.this, MainActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    public static Context getGameContext() {
        return gameContext;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        //Clean up game panel first
        if (gamePanel != null) {
            gamePanel.cleanup();
        }

        //Clean up listener
        if (receivePlayersInfo != null) {
            receivePlayersInfo.cleanup();
        }

        //Disconnect websocket (in case it wasn't already)
        GameWebSocketManager.disconnectWebSocket();

        Log.d(TAG, "GameActivity destroyed");
    }
}
