package com.example.androidexample;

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

    private ArrayList<PointF> squarePos = new ArrayList<>(); //To hold the created squares

    private Random rand = new Random();

    public GamePanel(Context context){
        super(context);
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this); //this is the surfaceholder that we already implemented. We do it this way so it's less messy

        redPaint.setColor(Color.RED);
    }

    //Big method for drawing on the class
    private void render(){
        Canvas c = surfaceHolder.lockCanvas();

        for(PointF pos : squarePos){
            c.drawRect(pos.x, pos.y , pos.x + 50, pos.y + 50, redPaint);
        }



        surfaceHolder.unlockCanvasAndPost(c); //Saying take this canvas and draw it
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        //if(event.getAction() == MotionEvent.ACTION_DOWN){
            squarePos.add(new PointF(event.getX(), event.getY()));

            render();
        //}
        //x = event.getX(); //updates the x and y coordinates

        //y = event.getY();



        return true;

    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {

    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        render();
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {

    }

}