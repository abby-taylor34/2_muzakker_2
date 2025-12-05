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

public class TouchEvents {

    private GamePanel gamePanel;
    private float xCenter = 250, yCenter = 700, radius = 100;
    private Paint circlePaint, yellowPaint;
    private boolean touchDown;

    //For Multitouch
    private int joystickPointerId = -1;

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

//        if(touchDown){
//            c.drawLine(xCenter, yCenter, touchX, touchY, yellowPaint);
//            c.drawLine(xCenter, yCenter, touchX, yCenter, yellowPaint);
//            c.drawLine(touchX, touchY, touchX, yCenter, yellowPaint);
//        }



    }

    private boolean checkInsideJoystick(PointF eventPos, int pointerId){
        float a = Math.abs(eventPos.x - xCenter); //Remember Pythagorean theorem lol
        float b = Math.abs(eventPos.y - yCenter);
        float c = (float)Math.hypot(a,b);

        if(c <= radius){ //Only activates if the joystick is pressed outside of the circles radius
            touchDown = true;
            joystickPointerId = pointerId;
            return true;
        }



        return false;
    }

    /**
     * Function that tracks the direction that the mouse from the center of the joystick
     * @param event
     * @return
     */
    public boolean touchEvent(MotionEvent event){
        final int action = event.getActionMasked();
        final int actionIndex = event.getActionIndex();
        final int pointerId = event.getPointerId(actionIndex);

        System.out.println("Action: " + action);
        System.out.println("actionIndex: " + actionIndex);
        System.out.println("pointerId: " + pointerId);
        System.out.println("-------------------");

        switch (action){
            case MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN:
//                System.out.println("Action: " + action);
//                System.out.println("actionIndex: " + actionIndex);
//                System.out.println("pointerId: " + pointerId);
//                System.out.println("-------------------");
                float x = event.getX(); //Gets the mouse's click coordinates
                float y = event.getY();

                PointF eventPos = new PointF(event.getX(actionIndex),event.getY(actionIndex));

                float a = Math.abs(x - xCenter); //Remember Pythagorean theorem lol
                float b = Math.abs(y - yCenter);
                float c = (float)Math.hypot(a,b);

                if(checkInsideJoystick(eventPos, pointerId)){ //Only activates if the joystick is pressed outside of the circles radius
                    touchDown = true;
                }
                break;
            case MotionEvent.ACTION_MOVE:

                if(touchDown){ //This part gets the where the mouse clicks and sends that information to the gamePanel

                    float xDiff = event.getX() - xCenter;
                    float yDiff = event.getY() - yCenter;

                    gamePanel.setPlayerMoveTrue(new PointF(xDiff, yDiff));
                }
                break;

            case MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP: //If we aren't clicking/touching the screen anymore, we don't want to more
//                System.out.println("Action: " + action);
//                System.out.println("actionIndex: " + actionIndex);
//                System.out.println("pointerId: " + pointerId);
//                System.out.println("-------------------");

                if(pointerId == joystickPointerId){
                    resetJoystickButton();
                }

                break;

        }
        return true;

    }
    private void resetJoystickButton(){
        touchDown = false;
        gamePanel.setPlayerMoveFalse();
        joystickPointerId = -1;
    }
}
