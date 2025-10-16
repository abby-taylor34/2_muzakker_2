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

    public GameMap(int[][] spriteIds){
        this.spriteIds = spriteIds;
    }

    public void draw(Canvas c){
        for(int j = 0; j < spriteIds.length; j++){
            for(int i = 0; i < spriteIds[j].length; i++){
                c.drawBitmap(Floor.OUTSIDE.getSprites(spriteIds[j][i]), i * GameConstants.Sprite.SIZE, j * GameConstants.Sprite.SIZE, null);
            }
        }
    }
}
