package cs.mimicry.mimicryfrontend.gameEngine.inputs;

/**
 * @Author: Cole Flickinger
 * Date last edited: 10/15/2025
 * This is the class for touch events. Represents the calculations for the joystick mostly
 */

import static androidx.core.content.ContextCompat.startActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.MotionEvent;

import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications.NotificationsWebSocketManager;

public class TouchEvents {

    private GamePanel gamePanel;

    private final PointF joystickCenterPosition = new PointF(250,800);
    private final PointF attackButtonCenter = new PointF(1850, 800);
    private final PointF leaveButtonCenter = new PointF(1850, 100);
    private final float radius = 100;
    private final float radius2 = 65;
    private Paint circlePaint, yellowPaint;
    private boolean touchDown;

    //For Multitouch
    private int joystickPointerId = -1;

    private int attackButtonPointerId = -1;

    private int leaveButtonPointerId = -1;
    public boolean attacking;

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
        c.drawCircle(joystickCenterPosition.x, joystickCenterPosition.y, radius, circlePaint);
        c.drawCircle(attackButtonCenter.x, attackButtonCenter.y, radius, circlePaint);
        c.drawCircle(leaveButtonCenter.x, leaveButtonCenter.y, radius2, circlePaint);

//        if(touchDown){
//            c.drawLine(xCenter, yCenter, touchX, touchY, yellowPaint);
//            c.drawLine(xCenter, yCenter, touchX, yCenter, yellowPaint);
//            c.drawLine(touchX, touchY, touchX, yCenter, yellowPaint);
//        }



    }


    private boolean isInsideRadius(PointF center, PointF eventPos){
        float a = Math.abs(eventPos.x - center.x); //Remember Pythagorean theorem lol
        float b = Math.abs(eventPos.y - center.y);
        float c = (float)Math.hypot(a,b);
        return c <= radius;
    }
    private boolean checkInsideAttackButton(PointF eventPos){
        return isInsideRadius(attackButtonCenter, eventPos);
    }

    private boolean checkInsideLeaveGame(PointF eventPos){
        return isInsideRadius(leaveButtonCenter, eventPos);
    }

    private boolean checkInsideJoystick(PointF eventPos, int pointerId){
        if(isInsideRadius(joystickCenterPosition, eventPos)){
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

//        System.out.println("Action: " + action);
//        System.out.println("actionIndex: " + actionIndex);
//        System.out.println("pointerId: " + pointerId);
//        System.out.println("-------------------");

        switch (action){
            case MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN:
//                System.out.println("Action: " + action);
//                System.out.println("actionIndex: " + actionIndex);
//                System.out.println("pointerId: " + pointerId);
//                System.out.println("-------------------");
                float x = event.getX(); //Gets the mouse's click coordinates
                float y = event.getY();

                PointF eventPos = new PointF(event.getX(actionIndex),event.getY(actionIndex));

                float a = Math.abs(x - joystickCenterPosition.x); //Remember Pythagorean theorem lol
                float b = Math.abs(y - joystickCenterPosition.y);
                float c = (float)Math.hypot(a,b);

                if(checkInsideJoystick(eventPos, pointerId)){ //Only activates if the joystick is pressed outside of the circles radius
                    touchDown = true;
                } else if (checkInsideAttackButton(eventPos)){
                    if(attackButtonPointerId < 0){
                        setAttacking(true);
                        attackButtonPointerId = pointerId;
                    }
                } else if (checkInsideLeaveGame(eventPos)){
                    if(leaveButtonPointerId < 0){
                        leaveButtonPointerId = pointerId;
                        System.out.println("I'm making it I'm makin it");
                        GameActivity.showAlert();

                    }
                }

                break;
            case MotionEvent.ACTION_MOVE:

                for(int i = 0; i < event.getPointerCount(); i++){
                    if(touchDown){
                        if(event.getPointerId(i) == joystickPointerId){
                            float xDiff = event.getX(i) - joystickCenterPosition.x;
                            float yDiff = event.getY(i) - joystickCenterPosition.y;
                            gamePanel.setPlayerMoveTrue(new PointF(xDiff, yDiff));
                        }
                    }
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
                if(pointerId == attackButtonPointerId){
                    setAttacking(false);
                    attackButtonPointerId = -1;
                }
                if(pointerId == leaveButtonPointerId){
                    leaveButtonPointerId = -1;
                }

                break;

        }
        return true;

    }

    private void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    public boolean getAttacking(){
        //System.out.println(attacking);
        return attacking;
    }

    private void resetJoystickButton(){
        touchDown = false;
        gamePanel.setPlayerMoveFalse();
        joystickPointerId = -1;
    }
}
