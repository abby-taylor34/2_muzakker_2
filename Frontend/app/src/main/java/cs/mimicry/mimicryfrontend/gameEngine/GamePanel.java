package cs.mimicry.mimicryfrontend.gameEngine;

/**
 * @Author: Cole Flickinger
 * Date last editted: 10/25/2025
 * This is the class that acts as the manager for everything.
 * Used to draw and update the game on a canvas/surfaceView
 */

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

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

import java.util.Arrays;
import java.util.Random;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;
import cs.mimicry.mimicryfrontend.gameEngine.environments.GameMap;
import cs.mimicry.mimicryfrontend.gameEngine.environments.MapManager;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.TouchEvents;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.SendPlayerInfo;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

public class GamePanel extends SurfaceView implements SurfaceHolder.Callback{
    private Paint redPaint = new Paint();
    private SurfaceHolder surfaceHolder; //Allows us to acess the surfaceHolder from other methods besides surfaceCreated
    private float cameraX;
    private float cameraY;
    private float playerCameraX, playerCameraY;
    private float player2PositionX, player2PositionY;
    protected boolean movePlayer;
    private PointF lastTouchDiff;
    private Random rand = new Random();
    private TouchEvents touchEvents;

    private float distance;

    //Testing map
    private MapManager mapManager;

    //PLAYER
    private Player player;
    private otherPlayerCharacter player2;

    private SendPlayerInfo sendPlayerInfo;
    private Coordinates coordinates;

    private GameLoop gameLoop;

    /**
     * Here we run the actual game engine and initialize our variables
     * @param context
     */
    public GamePanel(Context context){
        super(context);
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this); //this is the surfaceholder that we already implemented. We do it this way so it's less messy
        touchEvents = new TouchEvents(this);

        redPaint.setColor(Color.RED);

        gameLoop = new GameLoop(this);

        mapManager = new MapManager();

        player = new Player();

        player2 = new otherPlayerCharacter(mapManager.getPlayer2PositionValues(), GameCharacters.PLAYERTWO);

        sendPlayerInfo = new SendPlayerInfo();

        coordinates = new Coordinates();
    }

    /**
     * Renders the game on a canvas
     */
    public void render(){
        Canvas c = surfaceHolder.lockCanvas();
        c.drawColor(Color.BLACK); //This is a temporary fix I think

        mapManager.draw(c);

        //c.drawBitmap(GameCharacters.PLAYER.getSpriteSheet(), 500, 500, null);
        //c.drawColor(Color.BLACK);

        drawPlayer(c);

        drawOtherPlayer(c, player2);

        touchEvents.draw(c);

        surfaceHolder.unlockCanvasAndPost(c); //Saying take this canvas and draw it
    }

    private void drawPlayer(Canvas c) {
        c.drawBitmap(player.getGameCharType().getSprite(
                player.getAnimationIndex(), player.getFaceDir()) , //Recieving the direction the player is facing
                player.getHitbox().left, player.getHitbox().top, //Setting the hitbox
                null); //the paint which is null
    }

    /**
     * For further implementation, we use polymorphism(big word!) so we can render whatever character, npc or monster from this
     * @param canvas
     * @param c
     */
    private void drawCharacter(Canvas canvas, Characters c){
        canvas.drawBitmap(c.getGameCharType().getSprite(
                c.getAnimationIndex(), c.getFaceDir()),
                c.getHitbox().left + cameraX, c.getHitbox().top + cameraY,
                null);
    }

    private void drawOtherPlayer(Canvas canvas, Characters c){
        canvas.drawBitmap(c.getGameCharType().getSprite(
                        c.getAnimationIndex(), c.getFaceDir()),
                c.getHitbox().left + playerCameraX, c.getHitbox().top + playerCameraY,
                null);
        //System.out.println("hello I'm drawing");
    }

    public void update(double delta){

        updatePlayerMove(delta);
        player.update(delta, movePlayer);
        //Can add the same thing for any characters

        mapManager.setCameraValues(cameraX, cameraY);
        mapManager.setPlayerCameraValues(playerCameraX, playerCameraY);
        //mapManager.setPlayer2PositionValues(player2PositionX, player2PositionY);
        //System.out.println(mapManager.getCameraX());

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
        float baseSpeed = (float)delta * 300;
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

        distance += xSpeed;

        playerCameraX += xSpeed * baseSpeed * -1; //The coords
        cameraX += xSpeed * baseSpeed * -1; //For tracking the top left part of the screen
        //Log.d("cameraX", "" + cameraX);
        //System.out.println(baseSpeed);
        playerCameraY += ySpeed * baseSpeed * -1; //The coords
        cameraY += ySpeed * baseSpeed * -1; //For tracking the top left part of the screen
        //System.out.println(cameraX + ", " + cameraY);

        sendPlayerInfo.receivedCoord(playerCameraX, playerCameraY);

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