package cs.mimicry.mimicryfrontend.gameEngine;

/**
 * @Author: Cole Flickinger
 * Date last editted: 10/25/2025
 * This is the class that acts as the manager for everything.
 * Used to draw and update the game on a canvas/surfaceView
 */

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.getGameContext;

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

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Weapons;
import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;
import cs.mimicry.mimicryfrontend.gameEngine.environments.GameMap;
import cs.mimicry.mimicryfrontend.gameEngine.environments.MapManager;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.HelpMethods;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.TouchEvents;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.GameWebSocketManager;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.ReceivePlayersInfo;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.SendPlayerInfo;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;



public class GamePanel extends SurfaceView implements SurfaceHolder.Callback{
    private Paint redPaint = new Paint();
    private SurfaceHolder surfaceHolder; //Allows us to acess the surfaceHolder from other methods besides surfaceCreated

    private float playerX = GAME_WIDTH / 2, playerY = GAME_HEIGHT / 2;
    private float cameraX = 0;
    private float cameraY = 0;
    private float playerCameraX, playerCameraY;
    private float otherPlayerPositionX = 50, otherPlayerPositionY = 100;
    protected boolean movePlayer;
    private PointF lastTouchDiff;
    private Random rand = new Random();
    private TouchEvents touchEvents;

    private RectF attackBox = null;

    //private float distance; //Testing Variable

    //Testing map
    private MapManager mapManager;

    //PLAYER
    private Player player;

    private Map<Long, otherPlayerCharacter> otherPlayers = new HashMap<>();

    private otherPlayerCharacter player2;

    private otherPlayerCharacter player3;

    private otherPlayerCharacter player4;

    private Coordinates[] spawnCoords;

    private SendPlayerInfo sendPlayerInfo;

    private Long userId;
    private Long gameId;
    private ReceivePlayersInfo receivePlayersInfo;
    private GameLoop gameLoop;

    /**
     * Here we run the actual game engine and initialize our variables
     * @param context
     */
    public GamePanel(Context context, long userId, long gameId){ //Omit userId and gameId
        super(context);
        this.userId = userId;
        this.gameId = gameId;
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this); //this is the surfaceholder that we already implemented. We do it this way so it's less messy
        touchEvents = new TouchEvents(this);

        redPaint.setColor(Color.RED);

        gameLoop = new GameLoop(this);

        mapManager = new MapManager(context);

        player = new Player();

        spawnCoords = new Coordinates[4];

        mapManager.setCameraValues(cameraX, cameraY);

        mapManager.setPlayerMapPosition(spawnCoords);

        updateWeaponHitbox();


        /* Other Players */
        //Player in the bottom left
        player2 = new otherPlayerCharacter(new PointF(
                spawnCoords[1].getCoordX(),
                spawnCoords[1].getCoordY()),
                GameCharacters.OTHER_PLAYER);

        //Player in the top left
        player3 = new otherPlayerCharacter(new PointF(
                spawnCoords[2].getCoordX(),
                spawnCoords[2].getCoordY()),
                GameCharacters.OTHER_PLAYER);

        //Player in the top right
        player4 = new otherPlayerCharacter(new PointF(
                spawnCoords[3].getCoordX(),
                spawnCoords[3].getCoordY()),
                GameCharacters.OTHER_PLAYER);

        //mapManager.setOtherPlayerPositionValues(otherPlayerPositionX,otherPlayerPositionY);

        //Player in the bottom right
        playerCameraX = spawnCoords[0].getCoordX() * -1;
        playerCameraY = spawnCoords[0].getCoordY() * -1;
    }

    /**
     * Renders the game on a canvas
     */
    public void render() {
        Canvas c = surfaceHolder.lockCanvas();
        c.drawColor(Color.BLACK);

        mapManager.draw(c);

        // Draw the main player
        drawPlayer(c);

        // Draw all other players
        for (otherPlayerCharacter otherPlayer : otherPlayers.values()) {
            drawCharacter(c, otherPlayer);
        }

        touchEvents.draw(c);

        surfaceHolder.unlockCanvasAndPost(c);
    }

    private void drawPlayer(Canvas c) {
        c.drawBitmap(player.getGameCharType().getSprite(
                getAniIndex(), player.getFaceDir()) , //Recieving the direction the player is facing
                player.getHitbox().left, player.getHitbox().top, //Setting the hitbox
                null); //the paint which is null
        //redPaint.setStrokeWidth(1);
        //c.drawRect(player.getHitbox(), redPaint); Checking hitbox

        c.drawRect(attackBox, redPaint);

        drawWeapon(c);

        //System.out.println("Player hitbox: " + player.getHitbox().left + ", " + player.getHitbox().top);
        //System.out.println("Player character: "  + playerCameraX);

        //System.out.println("Player1: " + player.getHitbox().left);
        //System.out.println("Player1: " + player.getHitbox().top);
    }

    private int getAniIndex(){
        if(touchEvents.getAttacking()) {
            return 4;
        }
        return player.getAnimationIndex();
    }

    private void drawWeapon(Canvas c) {
        // Get the center point for rotation
        float rotationCenterX = attackBox.centerX();
        float rotationCenterY = attackBox.centerY();

        // Save the canvas state
        c.save();

        // Rotate around the center of the attackBox
        c.rotate(getWepRotation(), rotationCenterX, rotationCenterY);

        // Get the offset for this direction
        PointF offset = getWepDrawOffset();

        // Draw the weapon with offset from attackBox position
        float drawX = attackBox.left + offset.x;
        float drawY = attackBox.top + offset.y;

        c.drawBitmap(Weapons.BIG_SWORD.getWeaponImage(), drawX, drawY, null);

        // Restore the canvas state
        c.restore();
    }

    private PointF getWepDrawOffset() {
        // Adjust these values to fine-tune weapon sprite positioning
        // Positive X = right, Negative X = left
        // Positive Y = down, Negative Y = up
        float scale = GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER;

        return switch(player.getFaceDir()){
            case GameConstants.Face_dir.UP ->
                    new PointF(0, 0);  // Adjust these values

            case GameConstants.Face_dir.DOWN ->
                    new PointF(0, 0);  // Adjust these values

            case GameConstants.Face_dir.LEFT ->
                    new PointF( Weapons.BIG_SWORD.getWidth()/2, -1 * (Weapons.BIG_SWORD.getHeight() / 3));  // Adjust these values

            case GameConstants.Face_dir.RIGHT ->
                    new PointF(Weapons.BIG_SWORD.getWidth()/2, -1 * (Weapons.BIG_SWORD.getHeight() / 3));  // Adjust these values

            default -> new PointF(0, 0);
        };
    }

    private float getWepRotation() {
        return switch(player.getFaceDir()){
            case GameConstants.Face_dir.RIGHT -> 90;
            case GameConstants.Face_dir.DOWN -> 180;
            case GameConstants.Face_dir.LEFT -> 270;
            default -> 0; // UP
        };
    }

    /**
     * Check if the player's weapon is hitting any other players
     * Call this when the player attacks
     */
    public void checkWeaponCollisions() {
        if (attackBox == null) return;

        // Check collision with player2
        if (isHittingPlayer(player2)) {
            onPlayerHit(player2);
        }

        // Check collision with player3
        if (isHittingPlayer(player3)) {
            onPlayerHit(player3);
        }

        // Check collision with player4
        if (isHittingPlayer(player4)) {
            onPlayerHit(player4);
        }
    }

    /**
     * Check if weapon attackBox intersects with a player's hitbox
     * Takes camera offset into account
     */
    private boolean isHittingPlayer(otherPlayerCharacter otherPlayer) {
        if (otherPlayer == null) return false;

        // Get the other player's hitbox in screen space (with camera applied)
        RectF otherPlayerScreenHitbox = otherPlayer.getScreenHitbox(playerCameraX, playerCameraY);

        // Check if attackBox intersects with the other player's screen hitbox
        return RectF.intersects(attackBox, otherPlayerScreenHitbox);
    }

    /**
     * Handle what happens when a player is hit
     */
    private void onPlayerHit(otherPlayerCharacter hitPlayer) {
        Log.d("GamePanel", "Hit player at position: " + hitPlayer.getPosX() + ", " + hitPlayer.getPosY());

        // Add your damage logic here
        // Examples:
        // - Reduce player health
        // - Play hit animation
        // - Send hit event to server
        // - Display damage numbers
    }

    /**
     * Alternative: Get all players currently being hit by the weapon
     */
    public java.util.List<otherPlayerCharacter> getPlayersHitByWeapon() {
        java.util.List<otherPlayerCharacter> hitPlayers = new java.util.ArrayList<>();

        if (attackBox == null) return hitPlayers;

        if (isHittingPlayer(player2)) hitPlayers.add(player2);
        if (isHittingPlayer(player3)) hitPlayers.add(player3);
        if (isHittingPlayer(player4)) hitPlayers.add(player4);

        return hitPlayers;
    }

    /**
     * Updated drawCharacter to visualize hitboxes (for debugging)
     */
    private void drawCharacter(Canvas canvas, Characters c) {
        // Draw the character sprite
        canvas.drawBitmap(c.getGameCharType().getSprite(
                        c.getAnimationIndex(), c.getFaceDir()),
                c.getHitbox().left + playerCameraX,
                c.getHitbox().top + playerCameraY,
                null);

        // Optional: Draw hitbox for debugging
        // Uncomment to visualize hitboxes

    Paint debugPaint = new Paint();
    debugPaint.setColor(Color.BLUE);
    debugPaint.setStyle(Paint.Style.STROKE);
    debugPaint.setStrokeWidth(3);

    RectF screenHitbox = ((otherPlayerCharacter)c).getScreenHitbox(playerCameraX, playerCameraY);
    canvas.drawRect(screenHitbox, debugPaint);

    }

    public void update(double delta){
        updatePlayerMove(delta);
        player.update(delta, movePlayer);
        updateWeaponHitbox();
        //Can add the same thing for any characters
        //System.out.println(playerCameraX);
        mapManager.setCameraValues(cameraX, cameraY);
        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
        //mapManager.setOtherPlayerPositionValues(player2.getPosX(), player2.getPosY());
        //mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
        //System.out.println(playerCameraX);
    }

    private void updateWeaponHitbox() {
        PointF pos = getWepPos();
        float width = getWepWidth();
        float height = getWepHeight();

        attackBox = new RectF(pos.x, pos.y, pos.x + height, pos.y + width);
    }

    private float getWepHeight() {
        return switch(player.getFaceDir()){
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                Weapons.BIG_SWORD.getWidth();
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    private float getWepWidth() {
        return switch(player.getFaceDir()){
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT->
                    Weapons.BIG_SWORD.getWidth();
            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    private PointF getWepPos() {
        return switch(player.getFaceDir()){

            case GameConstants.Face_dir.UP ->
                new PointF(
                        player.getHitbox().left,
                        player.getHitbox().top - Weapons.BIG_SWORD.getHeight()
                );

            case GameConstants.Face_dir.DOWN ->
                    new PointF(
                            player.getHitbox().left + 2.5f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER,
                            player.getHitbox().bottom
                    );

            case GameConstants.Face_dir.LEFT ->
                    new PointF(
                            player.getHitbox().left - Weapons.BIG_SWORD.getHeight(),
                            player.getHitbox().bottom - Weapons.BIG_SWORD.getWidth() - 0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER
                    );

            case GameConstants.Face_dir.RIGHT ->
                    new PointF(
                            player.getHitbox().right,
                            player.getHitbox().bottom - Weapons.BIG_SWORD.getWidth() - 0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER
                    );

            default -> throw new IllegalStateException("Unexpected value: " + player.getFaceDir());
        };
    }

    /**
     * Updates the player position from our delta.
     * We mutliply by 300 as a sort of magic number, simply multiplies the amount moved by
     * a bunch in order to get actual results.
     * From this, we find the angle of movement from the ratio
     * of the point we got from our TouchEvents touchEvent method.
     * Inside of this, we check to see if the angle that we're moving
     * at is greater or less than in certain directions in order to see
     * what direction the character should be facing.
     * @param delta
     */
    private void updatePlayerMove(double delta){
        if(!movePlayer){
            return;
        }
        float baseSpeed = (float)delta * 600;
        //Change in Y / Change in X
        //Now we put it into arctan

        float ratio = Math.abs(lastTouchDiff.y) / Math.abs(lastTouchDiff.x);
        double angle = Math.atan(ratio); //Returns the angle in radians

        float xSpeed = (float)Math.cos(angle);
        float ySpeed = (float)Math.sin(angle);

        if(xSpeed > ySpeed){
            if(lastTouchDiff.x > 0){
                player.setFaceDir( GameConstants.Face_dir.RIGHT );
            } else {
                player.setFaceDir( GameConstants.Face_dir.LEFT );
            }
        } else {
            if(lastTouchDiff.y > 0){
                player.setFaceDir( GameConstants.Face_dir.DOWN);
            } else {
                player.setFaceDir( GameConstants.Face_dir.UP);
            }
        }

        if(lastTouchDiff.x < 0){
            xSpeed *= -1;
        }
        if(lastTouchDiff.y < 0) {
            ySpeed *= -1;
        }

        int pWidth = GameConstants.Sprite.CHARACTER_DEFAULT_SIZE;
        int pHeight = GameConstants.Sprite.CHARACTER_DEFAULT_SIZE;

        if (xSpeed <= 0){
            pWidth = 0;
        }
        if (ySpeed <= 0){
            pHeight = 0;
        }

        //distance += xSpeed;

        float deltaX = xSpeed * baseSpeed * -1;
        float deltaY = ySpeed * baseSpeed * -1;

        //float xPosToCheck = playerX + cameraX * -1 + deltaX * -1 + pWidth;
        //float yPosToCheck = playerY + cameraY * -1 + deltaY * -1 + pHeight;

       // if (HelpMethods.canWalkHere(xPosToCheck, yPosToCheck, mapManager.getCurrentMap())){
            playerCameraX += deltaX;
            playerCameraY += deltaY;
            //System.out.println(playerCameraY);
            //System.out.println(cameraY);
            //System.out.println(playerCameraX);
            //System.out.println(cameraX); //-22888.973
            //System.out.println(cameraY); //-23712.6
        //}

//        if (mapManager.canMoveHere(playerX + cameraX * -1 + deltaX * -1 + pWidth, playerY + cameraY * -1 + deltaY * -1 + pHeight)){
//            cameraX += deltaX; //The coords
//            Log.d("cameraX", "" + cameraX);
//            System.out.println(delta);
//            cameraY += deltaY; //The coords
//            System.out.println(cameraX + ", " + cameraY);
//        }

        //NEED TO UNCOMMENT WHEN TESTING
        //Here we send the players information
        GameWebSocketManager.getInstance().sendMovementUpdate(
                userId,
                gameId,
                playerCameraX,
                playerCameraY,
                player.getFaceDir()
        );

    }

    /**
     * Updates the position of another player
     */
    public void updateOtherPlayerPosition(Long userId, float x, float y, int direction) {
        otherPlayerCharacter player = otherPlayers.get(userId);
        if (player != null) {
            // Convert from backend coordinates to screen coordinates
            player.setPosition(new PointF(x, y));
            player.setFaceDir(direction);
        }
    }

    /**
     * Adds a new other player to the game
     */
    public void addOtherPlayer(Long userId, String username) {
        if (!otherPlayers.containsKey(userId)) {
            // Create a new other player character at a default spawn position
            otherPlayerCharacter newPlayer = new otherPlayerCharacter(
                    new PointF(0, 0),
                    GameCharacters.OTHER_PLAYER
            );
            otherPlayers.put(userId, newPlayer);
            Log.d("GamePanel", "Added player " + username + " (ID: " + userId + ")");
        }
    }

    /**
     * Removes a player who left the game
     */
    public void removeOtherPlayer(Long userId) {
        otherPlayerCharacter removed = otherPlayers.remove(userId);
        if (removed != null) {
            Log.d("GamePanel", "Removed player ID: " + userId);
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

                // Skip the current user
                if (playerId.equals(userId)) {
                    continue;
                }

                JSONObject position = playerObj.getJSONObject("position");
                float x = (float) position.getDouble("x");
                float y = (float) position.getDouble("y");
                boolean alive = playerObj.getBoolean("alive");

                otherPlayerCharacter player = otherPlayers.get(playerId);
                if (player != null && alive) {
                    player.setPosition(new PointF(x, y));
                } else if (!alive && player != null) {
                    // Remove dead players
                    otherPlayers.remove(playerId);
                }
            }
        } catch (Exception e) {
            Log.e("GamePanel", "Error updating all players", e);
        }
    }


    /**
     * See TouchEvents class
     * @param event The motion event.
     * @return
     */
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

    /**
     * Gets the points where the user clicks/touches to use
     * @param lastTouchDiff
     */
    public void setPlayerMoveTrue(PointF lastTouchDiff){
        movePlayer = true;
        this.lastTouchDiff = lastTouchDiff;
    }

    /**
     * Sets player movement on the gamePanel to false
     */
    public void setPlayerMoveFalse(){
        movePlayer = false;
        player.resetAnimation();
    }


}