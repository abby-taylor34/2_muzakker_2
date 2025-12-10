package cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces;


import android.graphics.Bitmap;
import android.graphics.BitmapFactory;


import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

/**
 * Interface for the getting of scaled pixel art
 */
public interface BitmapMethods {
    //Used to get rid of the scaling that the phone is natually trying to make us do
    BitmapFactory.Options option = new BitmapFactory.Options();


    /**
     * Gets the scaled bitmap
     * @param bitmap
     * @return
     */
    default Bitmap getScaledMap(Bitmap bitmap){
        return Bitmap.createScaledBitmap(bitmap, bitmap.getWidth() * GameConstants.Sprite.MAP_SCALE_MULTIPLIER, bitmap.getHeight() * GameConstants.Sprite.MAP_SCALE_MULTIPLIER, false);
    }


    /**
     * Gets the scaled characters
     * @param bitmap
     * @return
     */
    default Bitmap getScaledCharacter(Bitmap bitmap){
        return Bitmap.createScaledBitmap(bitmap, bitmap.getWidth() * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER, bitmap.getHeight() * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER, false);
    }
}
