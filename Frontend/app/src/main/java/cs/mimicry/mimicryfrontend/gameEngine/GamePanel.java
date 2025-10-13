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

import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends SurfaceView implements SurfaceHolder.Callback{

    private Paint redPaint = new Paint();

    private SurfaceHolder surfaceHolder; //Allows us to acess the surfaceHolder from other methods besides surfaceCreated

    //private float x;
    //private float y; //For the coordinates of the clicks

    private ArrayList<RndSquare> squares = new ArrayList<>(); //To hold the created squares

    private Random rand = new Random();

    private GameLoop gameLoop;

    public GamePanel(Context context){
        super(context);
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this); //this is the surfaceholder that we already implemented. We do it this way so it's less messy

        redPaint.setColor(Color.RED);

        gameLoop = new GameLoop(this);
    }

    public void move(){

    }

    //Big method for drawing on the class
    public void render(){
        Canvas c = surfaceHolder.lockCanvas();

        for(RndSquare square : squares){
            square.draw(c);
        }



        surfaceHolder.unlockCanvasAndPost(c); //Saying take this canvas and draw it
    }

    public void update(double delta){

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction() == MotionEvent.ACTION_DOWN){
            PointF pos = new PointF(event.getX(), event.getY());
            int color = Color.rgb(rand.nextInt(255),rand.nextInt(255), rand.nextInt(255));
            int size = 25 + rand.nextInt(100);

            squares.add(new RndSquare(pos, color, size));

            //render();
        }
        //x = event.getX(); //updates the x and y coordinates

        //y = event.getY();



        return true;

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

    private class RndSquare{
        private PointF pos;
        private int size;
        private Paint paint;
        public RndSquare(PointF pos, int color, int size){
            this.pos = pos;
            this.size = size;
            paint = new Paint();
            paint.setColor(color);
        }

        public void draw(Canvas c){
            c.drawRect(pos.x, pos.y , pos.x + size, pos.y + size, paint);
        }
    }

}