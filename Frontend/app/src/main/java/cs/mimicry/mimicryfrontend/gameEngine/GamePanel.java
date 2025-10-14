package cs.mimicry.mimicryfrontend.gameEngine;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import java.util.Random;

import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.TouchEvents;

public class GamePanel extends SurfaceView implements SurfaceHolder.Callback{

    private Paint redPaint = new Paint();

    private SurfaceHolder surfaceHolder; //Allows us to acess the surfaceHolder from other methods besides surfaceCreated

    private float x;
    private float y; //For the coordinates of the clicks
    private boolean movePlayer;
    private PointF lastTouchDiff;
    private Random rand = new Random();

    private TouchEvents touchEvents;

    private int playerAnimationIndexY;
    private int playerFaceDir;

    private int animationTick;
    //6 animations per second from 60 / animationSpeed
    private int animationSpeed = 10;


    private GameLoop gameLoop;

    public GamePanel(Context context){
        super(context);
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this); //this is the surfaceholder that we already implemented. We do it this way so it's less messy
        touchEvents = new TouchEvents(this);

        redPaint.setColor(Color.RED);

        gameLoop = new GameLoop(this);
    }

    public void move(){

    }

    //Big method for drawing on the class
    public void render(){
        Canvas c = surfaceHolder.lockCanvas();

        //c.drawBitmap(GameCharacters.PLAYER.getSpriteSheet(), 500, 500, null);
        c.drawColor(Color.BLACK);

        touchEvents.draw(c);

        c.drawBitmap(GameCharacters.PLAYER.getSprite(playerAnimationIndexY, playerFaceDir), x, y, null);

        surfaceHolder.unlockCanvasAndPost(c); //Saying take this canvas and draw it
    }

    public void update(double delta){

        updateAnimation();

        updatePlayerMove(delta);

    }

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

        if(lastTouchDiff.x < 0){
            xSpeed *= -1;
        }
        if(lastTouchDiff.y < 0) {
            ySpeed *= -1;
        }

        x = x +  xSpeed * baseSpeed;
        //System.out.println(baseSpeed);
        y = y + ySpeed * baseSpeed;
    }

    private void updateAnimation(){
        animationTick++;
        if(animationTick >= animationSpeed){
            animationTick = 0;
            playerAnimationIndexY++;
            if(playerAnimationIndexY >= 4){
                playerAnimationIndexY = 0;
            }
        }
    }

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

    //We want to check to see if the player wants to move or not
    public void setPlayerMoveTrue(PointF lastTouchDiff){
        movePlayer = true;
        this.lastTouchDiff = lastTouchDiff;
    }

    public void setPlayerMoveFalse(){
        movePlayer = false;
    }



}