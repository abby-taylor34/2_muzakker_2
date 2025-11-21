package cs.mimicry.mimicryfrontend.gameEngine.inputs;


/**
 * @Author: Cole Flickinger
 * Date last edited: 10/15/2025
 * This is the class for touch events. Represents the calculations for the joystick mostly
 */


import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.view.MotionEvent;


import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;

/**
 * Class for the on touch events of the game
 */
public class TouchEvents {


    private GamePanel gamePanel;
    private float xCenter = 250, yCenter = 700, radius = 100;
    private Paint circlePaint, yellowPaint;


    private float touchX, touchY;
    private boolean touchDown;


    /**
     * Constructor for the touch events
     @param gamePanel
     */
    public TouchEvents(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        circlePaint = new Paint();
        circlePaint.setStyle(Paint.Style.STROKE); //Lets us have a border instead of filled in
        circlePaint.setStrokeWidth(5);
        circlePaint.setColor(Color.RED);
        yellowPaint = new Paint();
        yellowPaint.setColor(Color.YELLOW);
    }


    /**
     * Draws the circle and line every update
     * @param c
     */
    public void draw(Canvas c){
        c.drawCircle(xCenter, yCenter, radius, circlePaint);
        if(touchDown){
            c.drawLine(xCenter, yCenter, touchX, touchY, yellowPaint);
            c.drawLine(xCenter, yCenter, touchX, yCenter, yellowPaint);
            c.drawLine(touchX, touchY, touchX, yCenter, yellowPaint);
        }

    }


    /**
     * Function that tracks the direction that the mouse from the center of the joystick
     * @param event
     * @return
     */
    public boolean touchEvent(MotionEvent event){
        switch (event.getAction()){
            case MotionEvent.ACTION_DOWN:
                float x = event.getX(); //Gets the mouse's click coordinates
                float y = event.getY();
                float a = Math.abs(x - xCenter); //Remember Pythagorean theorem lol
                float b = Math.abs(y - yCenter);
                float c = (float)Math.hypot(a,b);
                if(c <= radius){ //Only activates if the joystick is pressed outside of the circles radius
                    touchDown = true;
                    touchX = x;
                    touchY = y;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if(touchDown){ //This part gets the where the mouse clicks and sends that information to the gamePanel
                    touchX = event.getX();
                    touchY = event.getY();
                    float xDiff = touchX - xCenter;
                    float yDiff = touchY - yCenter;
                    gamePanel.setPlayerMoveTrue(new PointF(xDiff, yDiff));
                }
                break;
            case MotionEvent.ACTION_UP: //If we aren't clicking/touching the screen anymore, we don't want to more
                touchDown = false;
                gamePanel.setPlayerMoveFalse();
                break;
        }
        return true;
    }
}
