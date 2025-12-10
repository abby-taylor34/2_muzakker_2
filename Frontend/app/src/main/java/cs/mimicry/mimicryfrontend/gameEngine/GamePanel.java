package cs.mimicry.mimicryfrontend.gameEngine;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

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
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.DeathNotificationManager;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.GameWebSocketManager;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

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
    private long lastAttackTime = 0;
    private static final long ATTACK_COOLDOWN = 300; // ms
    private boolean attackSentThisFrame = false;
    private DeathNotificationManager notificationManager;

    public GamePanel(Context context, long userId, long gameId) {
        super(context);
        this.userId = userId;
        this.gameId = gameId;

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
        mySpawnIndex = (int)(userId % 4);
        initializePlayerAtSpawn(mySpawnIndex);

        notificationManager = new DeathNotificationManager(GAME_WIDTH, GAME_HEIGHT);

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

        //Draw notification manager
        notificationManager.draw(c);


        // Draw the main player (always at center of screen)
        drawPlayer(c);

        // Draw all other players
        for (otherPlayerCharacter otherPlayer : otherPlayers.values()) {
            drawOtherPlayer(c, otherPlayer);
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
        // Skip drawing dead players
        if (!otherPlayer.isAlive()) {
            return;
        }

        // Convert world position to screen position
        float screenX = otherPlayer.getPosX() + playerCameraX;
        float screenY = otherPlayer.getPosY() + playerCameraY;

        // Use attack animation if attacking
        int animIndex = otherPlayer.isCurrentlyAttacking() ? 4 : otherPlayer.getAnimationIndex();

        // Apply alpha for death fade
        Paint alphaPaint = null;
        if (otherPlayer.getDeathAlpha() < 1.0f) {
            alphaPaint = new Paint();
            alphaPaint.setAlpha((int)(255 * otherPlayer.getDeathAlpha()));
        }

        c.drawBitmap(
                otherPlayer.getGameCharType().getSprite(animIndex, otherPlayer.getFaceDir()),
                screenX,
                screenY,
                alphaPaint
        );

        // Debug: Draw hitbox (only if alive)
        if (otherPlayer.isAlive()) {
            RectF debugHitbox = new RectF(
                    screenX,
                    screenY,
                    screenX + otherPlayer.getHitbox().width(),
                    screenY + otherPlayer.getHitbox().height()
            );
            c.drawRect(debugHitbox, debugPaint);
        }

        // Draw weapon if attacking
        if (otherPlayer.isCurrentlyAttacking()) {
            drawOtherPlayerWeapon(c, otherPlayer);
        }
    }

    /**
     * Draw another player's weapon
     */
    private void drawOtherPlayerWeapon(Canvas c, otherPlayerCharacter player) {
        // Get weapon hitbox in world space
        RectF weaponBox = player.getWeaponHitbox();

        // Convert to screen space
        RectF screenWeaponBox = new RectF(
                weaponBox.left + playerCameraX,
                weaponBox.top + playerCameraY,
                weaponBox.right + playerCameraX,
                weaponBox.bottom + playerCameraY
        );

        // Draw weapon hitbox for debugging (yellow)
        Paint weaponDebugPaint = new Paint();
        weaponDebugPaint.setColor(Color.YELLOW);
        weaponDebugPaint.setAlpha(150);
        c.drawRect(screenWeaponBox, weaponDebugPaint);

        // Save canvas state
        c.save();

        // Rotate around weapon center
        c.rotate(player.getWeaponRotation(),
                screenWeaponBox.centerX(),
                screenWeaponBox.centerY());

        // Get offset for weapon sprite
        PointF offset = player.getWeaponDrawOffset();

        // Draw weapon sprite
        c.drawBitmap(
                Weapons.BIG_SWORD.getWeaponImage(),
                screenWeaponBox.left + offset.x,
                screenWeaponBox.top + offset.y,
                null
        );

        // Restore canvas
        c.restore();
    }

    /**
     * Checks if your weapon hitbox overlaps with any other player
     * Returns the userId of the hit player, or null if no hit
     */
//    private Long detectPlayerHit() {
//        if (attackBox == null) return null;
//
//        System.out.println("I'm working");
//
//        // Check collision with each other player
//        for (Map.Entry<Long, otherPlayerCharacter> entry : otherPlayers.entrySet()) {
//            Long otherPlayerId = entry.getKey();
//            otherPlayerCharacter otherPlayer = entry.getValue();
//
//            // Skip dead players
//            //if (!otherPlayer.isAlive()) continue;
//
//            // Get other player's world hitbox
//            RectF otherHitbox = otherPlayer.getWorldHitbox();
//
//            // Convert your attack box to world coordinates
//            RectF worldAttackBox = new RectF(
//                    attackBox.left - playerCameraX,
//                    attackBox.top - playerCameraY,
//                    attackBox.right - playerCameraX,
//                    attackBox.bottom - playerCameraY
//            );
//
//            // Check if weapon overlaps with player
//            if (RectF.intersects(worldAttackBox, otherHitbox)) {
//                Log.d(TAG, "Hit detected on player: " + otherPlayerId);
//                return otherPlayerId;
//            }
//        }
//
//        return null; // No hit
//    }

    private int getAniIndex() {
        if (touchEvents.getAttacking()) {
            // Only send attack once per attack animation
            if (!attackSentThisFrame) {
                attackSentThisFrame = true;

                // Detect which player (if any) was hit
                for (Map.Entry<Long, otherPlayerCharacter> entry : otherPlayers.entrySet()) {
                    Long targetId = entry.getKey();
                    // ... sends attack for EVERY player
                    // Send attack to backend
                    Log.i(TAG, "Sending attack - Target: " + (targetId != null ? targetId : "none"));
                    GameWebSocketManager.getInstance().sendPlayerAttack(
                            userId,
                            targetId,  // null if no hit, or the hit player's ID
                            gameId
                    );
                }
            }

            return 4; // Attack animation frame
        } else {
            // Reset flag when not attacking
            attackSentThisFrame = false;
        }

        return player.getAnimationIndex();
    }

    /**
     * Handle another player's attack animation
     */
    public void handleOtherPlayerAttack(Long attackerId, Long targetId) {
        otherPlayerCharacter attacker = otherPlayers.get(attackerId);
        if (attacker != null) {
            // Start their attack animation
            attacker.startAttack();

            Log.d(TAG, "Player " + attackerId + " is attacking player " + targetId);

            // Optional: If YOU are the target, show incoming attack warning
            if (targetId != null && targetId.equals(userId)) {
                Log.w(TAG, "You are being attacked by player " + attackerId);
                // TODO: Show "incoming attack" visual indicator
            }
        } else {
            Log.w(TAG, "Received attack for unknown player: " + attackerId);
        }
    }

    /**
     * Handle attack miss event
     */
    public void handlePlayerAttackMiss(Long attackerId, Long targetId) {
        Log.d(TAG, "Player " + attackerId + " missed attack on player " + targetId);

        if (attackerId.equals(userId)) {
            Log.i(TAG, "Your attack missed!");
            // TODO: Show "MISS" indicator on screen
        }
    }

    /**
     * Handle player damage event
     */
    public void handlePlayerDamaged(Long attackerId, Long targetId, int damage, int remainingHp) {
        // Check if YOU were damaged
        if (targetId.equals(userId)) {
            Log.e(TAG, "you took " + damage + " damage from player " + attackerId + ". HP: " + remainingHp);

            // TODO: Update YOUR HP bar/display
            // player.setHp(remainingHp); // If you track HP in Player class

            // TODO: Visual effects for taking damage
            // - Flash screen red
            // - Shake camera
            // - Show damage number floating up
            // - Play hurt sound

            // TODO: Check if you're low HP and show warning
            if (remainingHp < 30) {
                Log.w(TAG, "Health below 30");
                // Show low HP indicator (red border, heartbeat sound, etc.)
            }

        } else {
            // Another player was damaged
            otherPlayerCharacter target = otherPlayers.get(targetId);
            if (target != null) {
                // Update their HP
                target.setHp(remainingHp);

                Log.d(TAG, "Player " + targetId + " took " + damage + " damage. HP: " + remainingHp);

                // TODO: Show damage number floating above their head
                // TODO: Play hit effect (blood particle, spark, etc.)
                // TODO: Flash their sprite red briefly
            }
        }

        // Log the attacker's success
        if (attackerId.equals(userId)) {
            Log.i(TAG, "you hit player " + targetId + " for " + damage + " damage");
            // TODO: Show hit confirmation effect
            // TODO: Play satisfying "thunk" sound
            // TODO: Maybe add hit marker or damage number
        }
    }

    /**
     * Handle player kill event
     */
    public void handlePlayerKilled(Long attackerId, Long targetId, int xpGained) {
        // Check if YOU were killed
        if (targetId.equals(userId)) {
            Log.e(TAG, "You were killed by player " + attackerId + "!");

            // Get killer's name (or use ID if no name available)
            String killerName = "Player " + attackerId;
            otherPlayerCharacter killer = otherPlayers.get(attackerId);
            if (killer != null) {
                // If you store username in otherPlayerCharacter, use it
                // killerName = killer.getUsername();
            }

            // Show death screen with countdown to return to lobby
            notificationManager.showYouDied(killerName);

            // Disable player controls during death
            movePlayer = false;

            // The update() method will automatically call returnToMainActivity()
            // when countdown reaches 0
        }
        // Check if YOU got the kill
        else if (attackerId.equals(userId)) {
            Log.i(TAG, "YOU KILLED player " + targetId + "! Gained " + xpGained + " XP!");

            // Get victim's name
            String victimName = "Player " + targetId;
            otherPlayerCharacter victim = otherPlayers.get(targetId);
            if (victim != null) {
                // victimName = victim.getUsername();
            }

            // Show kill notification
            notificationManager.showKillNotification(victimName, xpGained);

            // Add to kill feed
            notificationManager.addKillFeedEntry("You eliminated " + victimName, 0);

            // TODO: Update your XP display
            // player.addXp(xpGained);

            // TODO: Play victory sound
            // soundManager.playKillSound();
        }
        // Another player killed someone else
        else {
            Log.d(TAG, "Player " + attackerId + " killed player " + targetId);

            // Get names
            String attackerName = "Player " + attackerId;
            String victimName = "Player " + targetId;

            otherPlayerCharacter attacker = otherPlayers.get(attackerId);
            otherPlayerCharacter victim = otherPlayers.get(targetId);

            if (attacker != null) {
                // attackerName = attacker.getUsername();
            }
            if (victim != null) {
                // victimName = victim.getUsername();
            }

            // Show in kill feed
            notificationManager.addKillFeedEntry(attackerName, victimName);
        }

        // Handle the dead player's visual state
        otherPlayerCharacter deadPlayer = otherPlayers.get(targetId);
        if (deadPlayer != null) {
            // Mark as dead
            deadPlayer.setAlive(false);

            // Start death animation (fade out)
            deadPlayer.startDeathAnimation();

            // Remove after a short delay to show death animation
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                otherPlayers.remove(targetId);
                Log.d(TAG, "Removed dead player " + targetId + " from game");
            }, 1000); // 1 second delay

            Log.d(TAG, "Player " + targetId + " is now dead");
        }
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
        notificationManager.update(delta);
        if (notificationManager.shouldReturnToLobby()) {
            returnToMainActivity();
        }
        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
    }

    /**
     * Clean up resources before leaving the game
     */
    public void cleanup() {
        // Stop the game loop thread
        if (gameLoop != null) {
            gameLoop.stopGameLoop();
        }

        // Disconnect websocket
        GameWebSocketManager.disconnectWebSocket();

        Log.d(TAG, "GamePanel cleaned up");
    }

    /**
     * Return to main activity (lobby)
     */
    private void returnToMainActivity() {
        Activity activity = (Activity) getContext();
        if (activity != null) {
            activity.runOnUiThread(() -> {
                // Clean up first
                cleanup();

                // Create intent to return to MainActivity
                Intent intent = new Intent(getContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

                // Optional: Pass back user data
                if (GameActivity.userModel != null) {
                    intent.putExtra("user", GameActivity.userModel);
                }

                activity.startActivity(intent);
                activity.finish();
            });
        }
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
        System.out.println("otherPlayerCharacter id");
        if (player != null) {
            System.out.println("we're making it here");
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
            // Create at world origin (will be updated when we receive their position)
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
        if (gameLoop != null) {
            gameLoop.stopGameLoop();
        }
    }

    public void setPlayerMoveTrue(PointF lastTouchDiff) {
        movePlayer = true;
        this.lastTouchDiff = lastTouchDiff;
    }

    public void setPlayerMoveFalse() {
        movePlayer = false;
        player.resetAnimation();
    }

    // ========================================================================
    // GETTER METHODS FOR TOUCHEVENTS
    // ========================================================================

    public Long getUserId() {
        return userId;
    }

    public Long getGameId() {
        return gameId;
    }

    public float getPlayerWorldX() {
        return playerWorldX;
    }

    public float getPlayerWorldY() {
        return playerWorldY;
    }

    public Player getPlayer() {
        return player;
    }
}