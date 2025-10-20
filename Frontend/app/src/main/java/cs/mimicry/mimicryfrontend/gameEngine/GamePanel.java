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
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.Random;

import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.environments.GameMap;
import cs.mimicry.mimicryfrontend.gameEngine.environments.MapManager;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.TouchEvents;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

public class GamePanel extends SurfaceView implements SurfaceHolder.Callback{
    private Paint redPaint = new Paint();
    private SurfaceHolder surfaceHolder; //Allows us to acess the surfaceHolder from other methods besides surfaceCreated
    private float playerX = GAME_WIDTH/2;
    private float playerY = GAME_HEIGHT/2; //For the coordinates of the player
    private float cameraX;
    private float cameraY;
    private boolean movePlayer;
    private PointF lastTouchDiff;
    private Random rand = new Random();
    private TouchEvents touchEvents;
    private int playerAnimationIndexY;
    private int playerFaceDir = GameConstants.Face_dir.DOWN;
    private int animationTick;

    //6 animations per second from 60 / animationSpeed
    private int animationSpeed = 10;

    //Testing map
    private MapManager mapManager;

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

        touchEvents.draw(c);

        c.drawBitmap(GameCharacters.PLAYER.getSprite(playerAnimationIndexY, playerFaceDir), playerX, playerY, null);

        surfaceHolder.unlockCanvasAndPost(c); //Saying take this canvas and draw it
    }

    public void update(double delta){

        updateAnimation();

        updatePlayerMove(delta);

        mapManager.setCameraValues(cameraX, cameraY);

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
                playerFaceDir = GameConstants.Face_dir.RIGHT;
            } else {
                playerFaceDir = GameConstants.Face_dir.LEFT;
            }
        } else {
            if(lastTouchDiff.y > 0){
                playerFaceDir = GameConstants.Face_dir.DOWN;
            } else {
                playerFaceDir = GameConstants.Face_dir.UP;
            }
        }

        if(lastTouchDiff.x < 0){
            xSpeed *= -1;
        }
        if(lastTouchDiff.y < 0) {
            ySpeed *= -1;
        }

        cameraX += xSpeed * baseSpeed * -1;
        //System.out.println(baseSpeed);
        cameraY += ySpeed * baseSpeed * -1;
    }

    /**
     * Updates the animation based on a spritesheet, we send this information
     * to our updatePlayerMove method.
     */
    private void updateAnimation(){
        if(!movePlayer){ //If the player isn't moving, don't animate
            return;
        }
        animationTick++;
        if(animationTick >= animationSpeed){
            animationTick = 0; //Start animation
            playerAnimationIndexY++;
            if(playerAnimationIndexY >= 4){
                playerAnimationIndexY = 0; //Reset animation
            }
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
        resetAnimation();
    }

    private void resetAnimation() {
        animationTick = 0;
        playerAnimationIndexY = 0;
    }


}