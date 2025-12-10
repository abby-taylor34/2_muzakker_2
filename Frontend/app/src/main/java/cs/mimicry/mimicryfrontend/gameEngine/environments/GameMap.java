
package cs.mimicry.mimicryfrontend.gameEngine.environments;
/**
 * @Author: Cole Flickinger
 * Date last edited: 15/10/2025
 * This is for the rendering of the tilesets for the game found in the drawable tab.
 */
import android.graphics.Canvas;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
/**
 * Constructor for the game map
 */
public class GameMap {
    private int[][] spriteIds;
    /**
     * We initialize the spriteIds from the 2D array
     * @param spriteIds
     */
    public GameMap(int[][] spriteIds){
        this.spriteIds = spriteIds;
    }
    /**
     * Here we can get specific sprites from the spritemap
     * @param xIndex
     * @param yIndex
     * @return
     */
    public int getSpriteId(int xIndex, int yIndex){
        return spriteIds[xIndex][yIndex];
    }
    /**
     * This gets the maps width
     * @return
     */
    public int getArrayWidth(){
        return spriteIds[0].length;
    }
    /**
     * This function gets the game maps height, may be changed later
     * @return
     */
    public int getArrayHeight(){
        return spriteIds.length;
    }

    public int getMapWidth(){ return getArrayWidth() * GameConstants.Sprite.MAP_DEFAULT_SIZE * GameConstants.Sprite.MAP_SCALE_MULTIPLIER; }

    public int getMapHeight(){ return getArrayHeight() * GameConstants.Sprite.MAP_DEFAULT_SIZE * GameConstants.Sprite.MAP_SCALE_MULTIPLIER; }


}
