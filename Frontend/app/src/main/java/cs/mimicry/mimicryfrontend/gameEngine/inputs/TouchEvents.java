package cs.mimicry.mimicryfrontend.gameEngine.inputs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.view.MotionEvent;

import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;

public class TouchEvents {

    private GamePanel gamePanel;
    private float xCenter = 540, yCenter = 1300, radius = 100;
    private Paint circlePaint, yellowPaint;

    private float touchX, touchY;
    private boolean touchDown;
    public TouchEvents(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        circlePaint = new Paint();
        circlePaint.setStyle(Paint.Style.STROKE); //Lets us have a border instead of filled in
        circlePaint.setStrokeWidth(5);
        circlePaint.setColor(Color.RED);
        yellowPaint = new Paint();
        yellowPaint.setColor(Color.YELLOW);
    }

    public void draw(Canvas c){
        c.drawCircle(xCenter, yCenter, radius, circlePaint);

        if(touchDown){
            c.drawLine(xCenter, yCenter, touchX, touchY, yellowPaint);
            c.drawLine(xCenter, yCenter, touchX, yCenter, yellowPaint);
            c.drawLine(touchX, touchY, touchX, yCenter, yellowPaint);
        }



    }

    public boolean touchEvent(MotionEvent event){
        switch (event.getAction()){
            case MotionEvent.ACTION_DOWN:
                float x = event.getX();
                float y = event.getY();

                float a = Math.abs(x - xCenter);
                float b = Math.abs(y - yCenter);
                float c = (float)Math.hypot(a,b);

                if(c <= radius){
                    touchDown = true;
                    touchX = x;
                    touchY = y;
                }
                break;
            case MotionEvent.ACTION_MOVE:

                if(touchDown){
                    touchX = event.getX();
                    touchY = event.getY();

                    float xDiff = touchX - xCenter;
                    float yDiff = touchY - yCenter;

                    gamePanel.setPlayerMoveTrue(new PointF(xDiff, yDiff));
                }
                break;

            case MotionEvent.ACTION_UP:
                touchDown = false;
                gamePanel.setPlayerMoveFalse();

                break;

        }
        return true;

    }
}
