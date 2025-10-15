package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces.BitmapMethods;

public enum GameCharacters implements BitmapMethods {
    PLAYER(R.drawable.ninja_sprite_sheet);
    private Bitmap spriteSheet; //Default image object

    private Bitmap[][] sprites = new Bitmap[7][4];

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

    public Bitmap getSpriteSheet(){
        return spriteSheet;
    }

    public Bitmap getSprite(int yPos, int xPos){
        return sprites[yPos][xPos];
    }
}
