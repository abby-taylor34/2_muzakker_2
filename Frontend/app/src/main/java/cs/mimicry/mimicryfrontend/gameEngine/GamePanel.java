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
    public GamePanel(Context context, Long userId, Long gameId){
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
                player.getAnimationIndex(), player.getFaceDir()) , //Recieving the direction the player is facing
                player.getHitbox().left, player.getHitbox().top, //Setting the hitbox
                null); //the paint which is null

        //System.out.println("Player hitbox: " + player.getHitbox().left + ", " + player.getHitbox().top);
        //System.out.println("Player character: "  + playerCameraX);

        //System.out.println("Player1: " + player.getHitbox().left);
        //System.out.println("Player1: " + player.getHitbox().top);
    }

    /**
     * For further implementation, we use polymorphism(big word!) so we can render whatever character, npc or monster from this
     * @param canvas
     * @param c
     */
    private void drawCharacter(Canvas canvas, Characters c/*, float posX, float posY*/){
        canvas.drawBitmap(c.getGameCharType().getSprite(
                c.getAnimationIndex(), c.getFaceDir()), c.getHitbox().left + playerCameraX, c.getHitbox().top + playerCameraY,
                /*player2.getPosX() + c.getHitbox().left, player2.getPosY() + c.getHitbox().right, */
                null);
        //System.out.println("second character " + playerCameraY);

        //float P2posX = spawnCoords[0].getCoordX() * -1 + cameraX;
        //float P2posY = spawnCoords[0].getCoordY() * -1 + cameraY;
        //System.out.println("Player2Y: " + P2posX);
        //System.out.println("Player2X: " + P2posY);
        //System.out.println(c.getGameCharType().toString());
        //System.out.println(posX);
        //System.out.println(posY);
        //float p2posX = player2.getPosX() + c.getHitbox().left;
        //float p2posY = player2.getPosY() + c.getHitbox().right;
        //System.out.println("Player2 x: " + p2posX);
        //System.out.println("Player2 y: " + p2posY);
        //System.out.println("Player2 hitbox: " + c.getHitbox().left);
        //System.out.println("Player2 hitbox: " + c.getHitbox().top);
    }

    public void update(double delta){
        updatePlayerMove(delta);
        player.update(delta, movePlayer);
        //Can add the same thing for any characters
        //System.out.println(playerCameraX);
        mapManager.setCameraValues(cameraX, cameraY);
        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
        //mapManager.setOtherPlayerPositionValues(player2.getPosX(), player2.getPosY());
        //mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
        //System.out.println(playerCameraX);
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