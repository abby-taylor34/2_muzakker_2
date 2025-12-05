package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @Author: Cole Flickinger
 * Date last edited: 10/22/2025
 */

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces.BitmapMethods;

/**
 * Enum to help manage the classes that display the map
 * by already scaling and containing the sprites from the tileSet
 */
public enum Floor implements BitmapMethods {
    //the stone golem tileset is located in drawables and is 21x2
    OUTSIDE(R.drawable.final_sg_tileset_copy,21,2);
    private Bitmap[] sprites;

    /**
     * Here we have the way that the map is scaled and gotten
     * Using the BitmapMethod described in the BitmapMethods interface
     * @param resId
     * @param tilesInWidth
     * @param tilesInHeight
     */
    Floor(int resId, int tilesInWidth, int tilesInHeight){
        option.inScaled = false;
        Bitmap spriteSheet = BitmapFactory.decodeResource(GameActivity.getGameContext().getResources(), resId, option);
        sprites = new Bitmap[tilesInHeight * tilesInWidth];
        for(int j = 0; j < tilesInHeight; j++){
            for(int i = 0; i < tilesInWidth; i++){
                int index = j * tilesInWidth + i;
                sprites[index] = getScaledMap(Bitmap.createBitmap(spriteSheet, GameConstants.Sprite.DEFAULT_SIZE * i, GameConstants.Sprite.DEFAULT_SIZE * j, GameConstants.Sprite.DEFAULT_SIZE, GameConstants.Sprite.DEFAULT_SIZE));
            }
        }
    }
    /*
    I was experiencing an off by one error so I took the tiles back one and it worked like a charm.
     */
    public Bitmap getSprites(int id){
        return sprites[id - 1];
    }

}
