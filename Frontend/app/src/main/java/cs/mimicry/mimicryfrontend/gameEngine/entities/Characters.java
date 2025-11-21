package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.util.Log;

import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

/**
 *
 */
public abstract class Characters extends Entity{
    protected int animationTick;
    protected int animationIndex;
    protected int faceDir = GameConstants.Face_dir.DOWN;
    protected final GameCharacters gameCharType;
    public Characters(PointF pos, GameCharacters gameCharType){
        super(pos, 1, 1);
        this.gameCharType = gameCharType;
    }

    /**
     * Updates the animation based on a spritesheet, we send this information
     * to our updatePlayerMove method.
     */
    protected void updateAnimation(){
        animationTick++;
        if(animationTick >= GameConstants.Animation.SPEED){
            animationTick = 0; //Start animation
            animationIndex++;
            //Log.d("Checking animation",  ""+ animationTick);
            if(animationIndex >= GameConstants.Animation.AMOUNT){
                animationIndex = 0; //Reset animation
            }
        }
    }

    public int getAnimationTick() {
        return animationTick;
    }

    public int getAnimationIndex() {
        return animationIndex;
    }

    public void resetAnimation() {
        animationTick = 0;
        animationIndex = 0;
    }

    public int getFaceDir() {
        return faceDir;
    }

    public void setFaceDir(int faceDir){
        this.faceDir = faceDir;
    }

    public GameCharacters getGameCharType() {
        return gameCharType;
    }
}
