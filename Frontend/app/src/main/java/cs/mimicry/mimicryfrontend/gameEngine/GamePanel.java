package cs.mimicry.mimicryfrontend.gameEngine;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Weapons;
import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;
import cs.mimicry.mimicryfrontend.gameEngine.environments.MapManager;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.TouchEvents;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.GameWebSocketManager;

public class GamePanel extends SurfaceView implements SurfaceHolder.Callback {
    private static final String TAG = "GamePanel";

    private Paint redPaint = new Paint();
    private Paint debugPaint = new Paint();
    private SurfaceHolder surfaceHolder;

    // World position (where you actually are in the game world)
    private float playerWorldX = 0;
    private float playerWorldY = 0;

    // Camera offset (for rendering - negative of world position)
    private float playerCameraX = 0;
    private float playerCameraY = 0;

    protected boolean movePlayer;
    private PointF lastTouchDiff;
    private TouchEvents touchEvents;
    private RectF attackBox = null;

    // Map
    private MapManager mapManager;
    private Coordinates[] spawnCoords;

    // Player
    private Player player;

    // Other players (use HashMap ONLY, remove player2, player3, player4)
    private Map<Long, otherPlayerCharacter> otherPlayers = new HashMap<>();

    // IDs
    private Long userId;
    private Long gameId;
    private int mySpawnIndex; // Which spawn point you got (0-3)

    private GameLoop gameLoop;

    public GamePanel(Context context, long userId, long gameId) {
        super(context);
        this.userId = userId;
        this.gameId = gameId;
        mySpawnIndex = (int)(userId % 4); //Modulo the players spawn index;
        System.out.println(mySpawnIndex);

        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
        touchEvents = new TouchEvents(this);

        redPaint.setColor(Color.RED);
        debugPaint.setColor(Color.CYAN);
        debugPaint.setStyle(Paint.Style.STROKE);
        debugPaint.setStrokeWidth(3);

        gameLoop = new GameLoop(this);
        mapManager = new MapManager(context);
        player = new Player();

        // Initialize spawn coordinates
        spawnCoords = new Coordinates[4];
        mapManager.setPlayerMapPosition(spawnCoords);

        // For now, assume you're spawn 0 (bottom right)
        // TODO: Backend should tell you which spawn you got
        initializePlayerAtSpawn(mySpawnIndex);

        Log.d(TAG, "Player initialized at spawn " + mySpawnIndex +
                ": world(" + playerWorldX + ", " + playerWorldY + ")");
    }

    /**
     * Initialize player at their assigned spawn point
     */
    private void initializePlayerAtSpawn(int spawnIndex) {
        if (spawnIndex < 0 || spawnIndex >= spawnCoords.length) {
            Log.e(TAG, "Invalid spawn index: " + spawnIndex);
            spawnIndex = 0;
        }

        // Set your world position to the spawn point
        playerWorldX = spawnCoords[spawnIndex].getCoordX();
        playerWorldY = spawnCoords[spawnIndex].getCoordY();

        // Camera is negative of your world position
        // This makes YOU appear at the center of the screen
        playerCameraX = -playerWorldX + (GAME_WIDTH / 2);
        playerCameraY = -playerWorldY + (GAME_HEIGHT / 2);

        Log.d(TAG, "Camera set to: (" + playerCameraX + ", " + playerCameraY + ")");
    }

    /**
     * Render the game
     */
    public void render() {
        Canvas c = surfaceHolder.lockCanvas();
        if (c == null) return;

        c.drawColor(Color.BLACK);

        // Draw map with camera offset
        mapManager.draw(c);

        // Draw the main player (always at center of screen)
        drawPlayer(c);

        // Draw all other players
        for (otherPlayerCharacter otherPlayer : otherPlayers.values()) {
            drawOtherPlayer(c, otherPlayer);
            //System.out.println(otherPlayers.values());
        }

        touchEvents.draw(c);

        surfaceHolder.unlockCanvasAndPost(c);
    }

    /**
     * Draw the main player (you)
     */
    private void drawPlayer(Canvas c) {
        // You're always drawn at the center of the screen
        c.drawBitmap(
                player.getGameCharType().getSprite(getAniIndex(), player.getFaceDir()),
                player.getHitbox().left,
                player.getHitbox().top,
                null
        );

        // Draw weapon
        if (attackBox != null) {
            c.drawRect(attackBox, redPaint);
            drawWeapon(c);
        }
    }

    /**
     * Draw other players with camera offset applied
     */
    private void drawOtherPlayer(Canvas c, otherPlayerCharacter otherPlayer) {
        // Convert world position to screen position
        float screenX = otherPlayer.getPosX() + playerCameraX;
        float screenY = otherPlayer.getPosY() + playerCameraY;

        System.out.println(screenX);

//        //Only draw if on screen (optimization)
//        if (screenX < -200 || screenX > GAME_WIDTH + 200 ||
//                screenY < -200 || screenY > GAME_HEIGHT + 200) {
//            return; //Off screen
//        }

        c.drawBitmap(
                otherPlayer.getGameCharType().getSprite(
                        otherPlayer.getAnimationIndex(),
                        otherPlayer.getFaceDir()
                ),
                screenX,
                screenY,
                null
        );

        // Debug: Draw hitbox
        RectF debugHitbox = new RectF(
                screenX,
                screenY,
                screenX + otherPlayer.getHitbox().width(),
                screenY + otherPlayer.getHitbox().height()
        );
        c.drawRect(debugHitbox, debugPaint);
    }

    private int getAniIndex() {
        if (touchEvents.getAttacking()) {
            return 4;
        }
        return player.getAnimationIndex();
    }

    private void drawWeapon(Canvas c) {
        float rotationCenterX = attackBox.centerX();
        float rotationCenterY = attackBox.centerY();
        c.save();
        c.rotate(getWepRotation(), rotationCenterX, rotationCenterY);
        PointF offset = getWepDrawOffset();
        float drawX = attackBox.left + offset.x;
        float drawY = attackBox.top + offset.y;
        c.drawBitmap(Weapons.BIG_SWORD.getWeaponImage(), drawX, drawY, null);
        c.restore();
    }

    private PointF getWepDrawOffset() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.UP -> new PointF(0, 0);
            case GameConstants.Face_dir.DOWN -> new PointF(0, 0);
            case GameConstants.Face_dir.LEFT ->
                    new PointF(Weapons.BIG_SWORD.getWidth()/2,
                            -1 * (Weapons.BIG_SWORD.getHeight() / 3));
            case GameConstants.Face_dir.RIGHT ->
                    new PointF(Weapons.BIG_SWORD.getWidth()/2,
                            -1 * (Weapons.BIG_SWORD.getHeight() / 3));
            default -> new PointF(0, 0);
        };
    }

    private float getWepRotation() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.RIGHT -> 90;
            case GameConstants.Face_dir.DOWN -> 180;
            case GameConstants.Face_dir.LEFT -> 270;
            default -> 0; // UP
        };
    }

    /**
     * Update game state
     */
    public void update(double delta) {
        updatePlayerMove(delta);
        player.update(delta, movePlayer);
        updateWeaponHitbox();
        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
    }

    private void updateWeaponHitbox() {
        PointF pos = getWepPos();
        float width = getWepWidth();
        float height = getWepHeight();
        attackBox = new RectF(pos.x, pos.y, pos.x + height, pos.y + width);
    }

    private float getWepHeight() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getWidth();
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    private float getWepWidth() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                    Weapons.BIG_SWORD.getWidth();
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    private PointF getWepPos() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.UP ->
                    new PointF(player.getHitbox().left,
                            player.getHitbox().top - Weapons.BIG_SWORD.getHeight());
            case GameConstants.Face_dir.DOWN ->
                    new PointF(player.getHitbox().left + 2.5f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER,
                            player.getHitbox().bottom);
            case GameConstants.Face_dir.LEFT ->
                    new PointF(player.getHitbox().left - Weapons.BIG_SWORD.getHeight(),
                            player.getHitbox().bottom - Weapons.BIG_SWORD.getWidth() -
                                    0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER);
            case GameConstants.Face_dir.RIGHT ->
                    new PointF(player.getHitbox().right,
                            player.getHitbox().bottom - Weapons.BIG_SWORD.getWidth() -
                                    0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER);
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    /**
     * Update player movement
     */
    private void updatePlayerMove(double delta) {
        if (!movePlayer) {
            return;
        }

        float baseSpeed = (float) delta * 600;
        float ratio = Math.abs(lastTouchDiff.y) / Math.abs(lastTouchDiff.x);
        double angle = Math.atan(ratio);

        float xSpeed = (float) Math.cos(angle);
        float ySpeed = (float) Math.sin(angle);

        // Set facing direction
        if (xSpeed > ySpeed) {
            player.setFaceDir(lastTouchDiff.x > 0 ?
                    GameConstants.Face_dir.RIGHT : GameConstants.Face_dir.LEFT);
        } else {
            player.setFaceDir(lastTouchDiff.y > 0 ?
                    GameConstants.Face_dir.DOWN : GameConstants.Face_dir.UP);
        }

        if (lastTouchDiff.x < 0) xSpeed *= -1;
        if (lastTouchDiff.y < 0) ySpeed *= -1;

        float deltaX = xSpeed * baseSpeed;
        float deltaY = ySpeed * baseSpeed;

        // Update world position
        playerWorldX += deltaX;
        playerWorldY += deltaY;

        // Update camera (opposite direction)
        playerCameraX -= deltaX;
        playerCameraY -= deltaY;

        // Send position to backend
        GameWebSocketManager.getInstance().sendMovementUpdate(
                userId,
                gameId,
                playerWorldX,  // Send actual world position
                playerWorldY,
                player.getFaceDir()
        );
    }

    // ========================================================================
    // MULTIPLAYER METHODS
    // ========================================================================

    /**
     * Updates the position of another player
     */
    public void updateOtherPlayerPosition(Long userId, float worldX, float worldY, int direction) {
        otherPlayerCharacter player = otherPlayers.get(userId);
        if (player != null) {
            // Store their WORLD position
            player.setPosition(worldX, worldY);
            player.setFaceDir(direction);

            Log.d(TAG, "Updated player " + userId + " to world(" + worldX + ", " + worldY + ")");
        }
    }

    /**
     * Adds a new other player to the game
     */
    public void addOtherPlayer(Long userId, String username) {
        if (!otherPlayers.containsKey(userId)) {
            //Create at world origin (will be updated when we receive their position)
            otherPlayerCharacter newPlayer = new otherPlayerCharacter(
                    new PointF(0, 0),
                    GameCharacters.OTHER_PLAYER
            );
            otherPlayers.put(userId, newPlayer);
            Log.d(TAG, "Added player " + username + " (ID: " + userId + ")");
        }
    }

    /**
     * Removes a player who left the game
     */
    public void removeOtherPlayer(Long userId) {
        otherPlayerCharacter removed = otherPlayers.remove(userId);
        if (removed != null) {
            Log.d(TAG, "Removed player ID: " + userId);
        }
    }

    /**
     * Updates all players from a tick update
     */
    public void updateAllPlayers(JSONArray players) {
        try {
            for (int i = 0; i < players.length(); i++) {
                JSONObject playerObj = players.getJSONObject(i);
                Long playerId = playerObj.getLong("id");

                // Skip yourself
                if (playerId.equals(userId)) {
                    continue;
                }

                JSONObject position = playerObj.getJSONObject("position");
                float worldX = (float) position.getDouble("x");
                float worldY = (float) position.getDouble("y");
                boolean alive = playerObj.getBoolean("alive");

                otherPlayerCharacter player = otherPlayers.get(playerId);

                if (player != null && alive) {
                    player.setPosition(worldX, worldY);
                } else if (!alive && player != null) {
                    otherPlayers.remove(playerId);
                } else if (alive && player == null) {
                    // Player exists but we haven't added them yet
                    String username = playerObj.getString("username");
                    addOtherPlayer(playerId, username);
                    player = otherPlayers.get(playerId);
                    if (player != null) {
                        player.setPosition(worldX, worldY);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating all players", e);
        }
    }

    // ========================================================================
    // SURFACE CALLBACKS
    // ========================================================================

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return touchEvents.touchEvent(event);
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        gameLoop.startGameLoop();
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
    }

    public void setPlayerMoveTrue(PointF lastTouchDiff) {
        movePlayer = true;
        this.lastTouchDiff = lastTouchDiff;
    }

    public void setPlayerMoveFalse() {
        movePlayer = false;
        player.resetAnimation();
    }
}