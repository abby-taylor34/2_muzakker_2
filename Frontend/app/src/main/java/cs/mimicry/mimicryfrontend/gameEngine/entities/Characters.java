package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.util.Log;
import static cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants.Sprite.MAP_DEFAULT_SIZE;

import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

/**
 * This is the further abstract class from entities which contains the animation index and animation tick.
 */
public abstract class Characters extends Entity{
    protected int animationTick;
    protected int animationIndex;
    protected int faceDir = GameConstants.Face_dir.DOWN;
    protected final GameCharacters gameCharType;
    public Characters(PointF pos, GameCharacters gameCharType){
        super(pos, MAP_DEFAULT_SIZE* 2, MAP_DEFAULT_SIZE* 2);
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

    /**
     * Getter for the animation tick
     * @return
     */
    public int getAnimationTick() {
        return animationTick;
    }

    /**
     * Gets the animation index
     * @return
     */
    public int getAnimationIndex() {
        return animationIndex;
    }

    /**
     * Resets the animation
     */
    public void resetAnimation() {
        animationTick = 0;
        animationIndex = 0;
    }

    /**
     * Getter of the face dir
     * @return
     */
    public int getFaceDir() {
        return faceDir;
    }

    /**
     * Setter of the faceDir
     * @param faceDir
     */
    public void setFaceDir(int faceDir){
        this.faceDir = faceDir;
    }

    /**
     * Getter of the gameCharType
     * @return
     */
    public GameCharacters getGameCharType() {
        return gameCharType;
    }
}
