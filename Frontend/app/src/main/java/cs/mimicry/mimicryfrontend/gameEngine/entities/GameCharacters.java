package cs.mimicry.mimicryfrontend.gameEngine.entities;

/**
 * @author: Cole Flickinger
 * Date last Edited: 15/10/2025
 * This is for rendering of the characters from the spritesheet in the drawable
 * I'm using bitmaps here because that's what the tutorial I used tells me to do
 */

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces.BitmapMethods;

/**
 * Enum that contains the sprite info for non-tiles
 */
public enum GameCharacters implements BitmapMethods {
    PLAYER(R.drawable.monkey_sprite_sheet),
    PLAYERTWO(R.drawable.caveman_sprite_sheet);
    private Bitmap spriteSheet; //Default image object

    private Bitmap[][] sprites = new Bitmap[7][4];

    /**
     * We gather the spritesheet through a gaggle of method calls.
     * Further down we render each sprite separately onto their own bitmap
     * where we scale them up and retain their info
     * @param resourceId
     */
    GameCharacters(int resourceId) {
        option.inScaled = false;
        /*
        The sprite sheet is decoded through BitmapFactory, where we need to get the context to get
        the resources in our res project folder, then we pass the resourceId to get the resourceId we want
         */
        spriteSheet = BitmapFactory.decodeResource(GameActivity.getGameContext().getResources(), resourceId, option);

        for(int j = 0; j < sprites.length; j++){
            for(int i = 0; i < sprites[j].length; i++){
                sprites[j][i] = getScaledMap(Bitmap.createBitmap(spriteSheet, GameConstants.Sprite.DEFAULT_SIZE * i, GameConstants.Sprite.DEFAULT_SIZE * j, GameConstants.Sprite.DEFAULT_SIZE, GameConstants.Sprite.DEFAULT_SIZE));
            }
        }
    }

    /**
     * Getter for the sprite sheet
     * @return
     */
    public Bitmap getSpriteSheet(){
        return spriteSheet;
    }

    /**
     * Returns a sprite at a certain position in the sprites 2D array
     * @param yPos
     * @param xPos
     * @return
     */
    public Bitmap getSprite(int yPos, int xPos){
        return sprites[yPos][xPos];
    }
}
