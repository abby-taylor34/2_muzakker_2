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

import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;

public class TouchEvents {

    private GamePanel gamePanel;

    private final PointF joystickCenterPosition = new PointF(250,800);
    private final PointF attackButtonCenter = new PointF(1850, 800);
    private final PointF leaveButtonCenter = new PointF(1850, 100);
    private final float radius = 100;
    private final float radius2 = 65;
    private Paint circlePaint, yellowPaint, disabledPaint;
    private boolean touchDown;

    //For Multitouch
    private int joystickPointerId = -1;
    private int attackButtonPointerId = -1;
    private int leaveButtonPointerId = -1;

    public boolean attacking;
    public boolean isAlive = true;

    /**
     * Constructor for the touch events
     */
    public TouchEvents(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        circlePaint = new Paint();
        circlePaint.setStyle(Paint.Style.STROKE); //Lets us have a border instead of filled in
        circlePaint.setStrokeWidth(5);
        circlePaint.setColor(Color.RED);

        yellowPaint = new Paint();
        yellowPaint.setColor(Color.YELLOW);

        // Paint for disabled buttons
        disabledPaint = new Paint();
        disabledPaint.setStyle(Paint.Style.STROKE);
        disabledPaint.setStrokeWidth(5);
        disabledPaint.setColor(Color.GRAY);
        disabledPaint.setAlpha(100); // Semi-transparent
    }

    /**
     * Draws the circle and line every update
     */
    public void draw(Canvas c){
        // Draw joystick (always visible)
        c.drawCircle(joystickCenterPosition.x, joystickCenterPosition.y, radius, circlePaint);

        // Draw attack button - grayed out if dead/spectating
        if (isAlive) {
            c.drawCircle(attackButtonCenter.x, attackButtonCenter.y, radius, circlePaint);
        } else {
            c.drawCircle(attackButtonCenter.x, attackButtonCenter.y, radius, disabledPaint);

            // Draw X over disabled attack button
            Paint xPaint = new Paint();
            xPaint.setColor(Color.GRAY);
            xPaint.setStrokeWidth(5);
            xPaint.setAlpha(150);
            float offset = radius * 0.6f;
            c.drawLine(attackButtonCenter.x - offset, attackButtonCenter.y - offset,
                    attackButtonCenter.x + offset, attackButtonCenter.y + offset, xPaint);
            c.drawLine(attackButtonCenter.x + offset, attackButtonCenter.y - offset,
                    attackButtonCenter.x - offset, attackButtonCenter.y + offset, xPaint);
        }

        // Draw leave button (always visible)
        c.drawCircle(leaveButtonCenter.x, leaveButtonCenter.y, radius2, circlePaint);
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
     */
    public boolean touchEvent(MotionEvent event){
        final int action = event.getActionMasked();
        final int actionIndex = event.getActionIndex();
        final int pointerId = event.getPointerId(actionIndex);

        switch (action){
            case MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN:
                float x = event.getX(); //Gets the mouse's click coordinates
                float y = event.getY();

                PointF eventPos = new PointF(event.getX(actionIndex),event.getY(actionIndex));

                float a = Math.abs(x - joystickCenterPosition.x); //Remember Pythagorean theorem lol
                float b = Math.abs(y - joystickCenterPosition.y);
                float c = (float)Math.hypot(a,b);

                if(checkInsideJoystick(eventPos, pointerId)){ //Only activates if the joystick is pressed
                    touchDown = true;
                } else if (checkInsideAttackButton(eventPos)){
                    // Only allow attacking if alive
                    if(attackButtonPointerId < 0 && isAlive){
                        setAttacking(true);
                        attackButtonPointerId = pointerId;
                    }
                } else if (checkInsideLeaveGame(eventPos)){
                    if(leaveButtonPointerId < 0){
                        leaveButtonPointerId = pointerId;
                        System.out.println("Leave button pressed");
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

            case MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP:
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

    public void setAttacking(boolean attacking) {
        // Only allow setting attacking to true if alive
        if (attacking && !isAlive) {
            this.attacking = false;
            return;
        }
        this.attacking = attacking;
    }

    public boolean getAttacking(){
        // Return false if dead/spectating, regardless of button state
        if (!isAlive) {
            return false;
        }
        return attacking;
    }

    private void resetJoystickButton(){
        touchDown = false;
        gamePanel.setPlayerMoveFalse();
        joystickPointerId = -1;
    }

    public void setAlive(boolean newAlive){
        this.isAlive = newAlive;

        // If player dies, immediately stop any ongoing attack
        if (!newAlive && attacking) {
            setAttacking(false);
            attackButtonPointerId = -1;
        }
    }

    public boolean isAlive() {
        return isAlive;
    }
}