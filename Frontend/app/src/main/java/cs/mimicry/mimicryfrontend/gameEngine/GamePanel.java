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

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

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

    // Other players
    private Map<Long, otherPlayerCharacter> otherPlayers = new HashMap<>();

    // IDs
    private Long userId;
    private Long gameId;
    private int mySpawnIndex; // Which spawn point you got (0-3)

    private GameLoop gameLoop;
    private boolean attackSentThisFrame = false;
    private DeathNotificationManager notificationManager;

    // Spectator mode and game state
    private boolean isSpectating = false;
    private boolean isAlive = true;
    private int myKills = 0;
    private int myXpGained = 0;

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

        // Draw notification manager
        notificationManager.draw(c);

        // Draw the main player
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
        Paint playerPaint = null;

        // If spectating, make yourself semi-transparent
        if (isSpectating) {
            playerPaint = new Paint();
            playerPaint.setAlpha(100); // 40% opacity
        }

        c.drawBitmap(
                player.getGameCharType().getSprite(getAniIndex(), player.getFaceDir()),
                player.getHitbox().left,
                player.getHitbox().top,
                playerPaint
        );

        // Draw weapon only if alive and attacking
        if (attackBox != null && touchEvents.getAttacking() && isAlive) {
            drawWeapon(c);
        }

        // Draw spectator indicator
        if (isSpectating) {
            Paint spectatorPaint = new Paint();
            spectatorPaint.setColor(Color.YELLOW);
            spectatorPaint.setTextSize(40);
            spectatorPaint.setTextAlign(Paint.Align.CENTER);
            spectatorPaint.setShadowLayer(5, 0, 0, Color.BLACK);
            c.drawText("SPECTATING", GAME_WIDTH / 2, 60, spectatorPaint);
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

        // Save canvas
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
     * Gets the index of the animation and determines whether it's an attack
     */
    private int getAniIndex() {
        // Spectators can't attack
        if (!isAlive || isSpectating) {
            return player.getAnimationIndex();
        }

        if (touchEvents.getAttacking()) {
            // Only send attack once per attack animation
            if (!attackSentThisFrame) {
                attackSentThisFrame = true;

                // Detect which player (if any) was hit
                for (Map.Entry<Long, otherPlayerCharacter> entry : otherPlayers.entrySet()) {
                    Long targetId = entry.getKey();
                    // sends attack for EVERY player to backend
                    Log.i(TAG, "Sending attack - Target: " + (targetId != null ? targetId : "none"));
                    GameWebSocketManager.getInstance().sendPlayerAttack(
                            userId,
                            targetId,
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

            // If YOU are the target, show incoming attack warning
            if (targetId != null && targetId.equals(userId)) {
                Log.w(TAG, "You are being attacked by player " + attackerId);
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
        }
    }

    /**
     * Handle player damage event
     */
    public void handlePlayerDamaged(Long attackerId, Long targetId, int damage, int remainingHp) {
        // Check if YOU were damaged
        if (targetId.equals(userId)) {
            Log.e(TAG, "you took " + damage + " damage from player " + attackerId + ". HP: " + remainingHp);

//            if (remainingHp < 30) {
//                Log.w(TAG, "Health below 30");
//            }

        } else {
            // Another player was damaged
            otherPlayerCharacter target = otherPlayers.get(targetId);
            if (target != null) {
                target.setHp(remainingHp);

                Log.d(TAG, "Player " + targetId + " took " + damage + " damage. HP: " + remainingHp);
            }
        }

        // Log the attacker's success
        if (attackerId.equals(userId)) {
            Log.i(TAG, "you hit player " + targetId + " for " + damage + " damage");
        }
    }

    /**
     * Handle player kill event
     */
    public void handlePlayerKilled(Long attackerId, Long targetId, int xpGained) {
        // Check if YOU were killed
        if (targetId.equals(userId)) {
            Log.e(TAG, "You were killed by player " + attackerId + "!");

            // Disable attacking
            touchEvents.setAttacking(false);
            touchEvents.setAlive(false);

            // Get the killer's name
            String killerName = "Player " + attackerId;
            otherPlayerCharacter killer = otherPlayers.get(attackerId);
            if (killer != null) {
                // killerName = killer.getUsername();
            }

            // Enter spectator mode instead of showing death screen
            enterSpectatorMode();

            // Show death notification
            notificationManager.showSpectatorDeath(killerName);
        }
        // Check if YOU got the kill
        else if (attackerId.equals(userId)) {
            Log.i(TAG, "YOU KILLED player " + targetId + "! Gained " + xpGained + " XP!");

            // Track your stats
            myKills++;
            myXpGained += xpGained;

            // Get victim's name
            String victimName = "Player " + targetId;
            otherPlayerCharacter victim = otherPlayers.get(targetId);
            if (victim != null) {
                // victimName = victim.getUsername();
            }

            // Show kill notification
            notificationManager.showKillNotification(victimName, xpGained);
            notificationManager.addKillFeedEntry("You eliminated " + victimName, 0);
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

            // Start death animation
            deadPlayer.startDeathAnimation();

            // Keep them in the game for spectators to see (don't remove immediately)
            Log.d(TAG, "Player " + targetId + " is now dead");
        }

        // Check if game is over (only 1 or 0 players left alive)
        if (isGameOver()) {
            // Find the winner
            Long winnerId = null;
            String winnerName = "Unknown";

            if (isAlive) {
                winnerId = userId;
                winnerName = "You";
            } else {
                for (Map.Entry<Long, otherPlayerCharacter> entry : otherPlayers.entrySet()) {
                    if (entry.getValue().isAlive()) {
                        winnerId = entry.getKey();
                        winnerName = "Player " + winnerId;
                        // winnerName = entry.getValue().getUsername();
                        break;
                    }
                }
            }

            Log.d(TAG, "Game Over! Winner: " + winnerName);

            // Navigate to win screen after a short delay
            final Long finalWinnerId = winnerId;
            final String finalWinnerName = winnerName;
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                if (finalWinnerId != null) {
                    navigateToGameWin(finalWinnerId, finalWinnerName);
                }
            }, 2000); // 2 second delay to show final kill
        }
    }

    /**
     * Enter spectator mode after death
     */
    private void enterSpectatorMode() {
        isSpectating = true;
        isAlive = false;

        Log.d(TAG, "Entered spectator mode");
    }

    /**
     * Check if only one player is left alive
     */
    private boolean isGameOver() {
        int aliveCount = 0;

        // Count alive players (including yourself if alive)
        if (isAlive) {
            aliveCount++;
        }

        for (Map.Entry<Long, otherPlayerCharacter> entry : otherPlayers.entrySet()) {
            if (entry.getValue().isAlive()) {
                aliveCount++;
            }
        }

        return aliveCount <= 1;
    }

    /**
     * Navigate to GameWin screen
     */
    private void navigateToGameWin(Long winnerId, String winnerName) {
        Activity activity = (Activity) getContext();
        if (activity != null) {
            activity.runOnUiThread(() -> {
                // Clean up first
                cleanup();

                // Create intent for GameWin screen
                Intent intent = new Intent(getContext(), GameWinActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

                // Pass game results
                intent.putExtra("winnerId", winnerId);
                intent.putExtra("winnerName", winnerName);
                intent.putExtra("kills", myKills);
                intent.putExtra("xpGained", myXpGained);
                intent.putExtra("isWinner", winnerId.equals(userId));

                // Pass back user data
                if (GameActivity.userModel != null) {
                    intent.putExtra("user", GameActivity.userModel);
                }

                activity.startActivity(intent);
                activity.finish();
            });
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

    /**
     * Gets draw offset of the weapon
     */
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
    public void update(double delta) throws InterruptedException {
        // Only allow movement if alive and not spectating
        if (isAlive && !isSpectating) {
            updatePlayerMove(delta);
        }

        player.update(delta, movePlayer && isAlive);

        if (isAlive) {
            updateWeaponHitbox();
        }

        notificationManager.update(delta);

        // No longer auto-return to lobby - we spectate and then go to GameWin screen

        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);

        // Update other players' animations
        for (otherPlayerCharacter otherPlayer : otherPlayers.values()) {
            otherPlayer.update(delta);
        }
    }

    /**
     * Clean up resources before leaving the game
     */
    public void cleanup() {
        // Stop the game loop thread
        if (gameLoop != null) {
            gameLoop.stopGameLoop();
        }

        // Disconnecting the websocket
        GameWebSocketManager.disconnectWebSocket();

        Log.d(TAG, "GamePanel cleaned up");
    }

    /**
     * Return to main activity (lobby) - kept for manual exits (e.g., back button)
     */
    private void returnToMainActivity() {
        Activity activity = (Activity) getContext();
        if (activity != null) {
            activity.runOnUiThread(() -> {
                // Clean up first
                cleanup();

                // Create the intent to return to MainActivity
                Intent intent = new Intent(getContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

                // Passing the user data back
                if (GameActivity.userModel != null) {
                    intent.putExtra("user", GameActivity.userModel);
                }

                activity.startActivity(intent);
                activity.finish();
            });
        }
    }

    /**
     * Updates the weapons hitbox
     */
    private void updateWeaponHitbox() {
        PointF pos = getWepPos();
        float width = getWepWidth();
        float height = getWepHeight();
        attackBox = new RectF(pos.x, pos.y, pos.x + height, pos.y + width);
    }

    /**
     * Gets the height of the weapon
     */
    private float getWepHeight() {
        return switch(player.getFaceDir()) {
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getWidth();
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    /**
     * Gets the weapons width
     */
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
    private void updatePlayerMove(double delta) throws InterruptedException {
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
                playerWorldX,
                playerWorldY,
                player.getFaceDir()
        );
        Thread.sleep(40);
    }

    // MULTIPLAYER METHODS

    /**
     * Updates the position of another player
     */
    public void updateOtherPlayerPosition(Long userId, float worldX, float worldY, int direction) {
        otherPlayerCharacter player = otherPlayers.get(userId);
        if (player != null) {
            // Store their WORLD position
            player.setPosition(worldX, worldY);
            player.setFaceDir(direction);

            //Log.d(TAG, "Updated player " + userId + " to world(" + worldX + ", " + worldY + ")");
        }
    }

    /**
     * Adds a new other player to the game
     */
    public void addOtherPlayer(Long userId, String username) {
        if (!otherPlayers.containsKey(userId)) {
            // Create at world origin to be updated later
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

    // SURFACE CALLBACKS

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

    // GETTERS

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