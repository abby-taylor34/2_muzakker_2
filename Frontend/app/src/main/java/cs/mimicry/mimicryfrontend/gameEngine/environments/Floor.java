package cs.mimicry.mimicryfrontend.gameEngine.environments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces.BitmapMethods;

public enum Floor implements BitmapMethods {
    OUTSIDE(R.drawable.tileset_test,22,26);
    private Bitmap[] sprites;

    Floor(int resId, int tilesInWidth, int tilesInHeight){
        option.inScaled = false;
        Bitmap spriteSheet = BitmapFactory.decodeResource(GameActivity.getGameContext().getResources(), resId, option);
        sprites = new Bitmap[tilesInHeight * tilesInWidth];
        for(int j = 0; j < tilesInHeight - 1; j++){
            for(int i = 0; i < tilesInWidth - 1; i++){
                int index = j * tilesInWidth + i;
                sprites[index] = getScaledMap(Bitmap.createBitmap(spriteSheet, GameConstants.Sprite.DEFAULT_SIZE * i, GameConstants.Sprite.DEFAULT_SIZE * j, GameConstants.Sprite.DEFAULT_SIZE, GameConstants.Sprite.DEFAULT_SIZE));
            }
        }
    }

    public Bitmap getSprites(int id){
        return sprites[id];
    }

}
