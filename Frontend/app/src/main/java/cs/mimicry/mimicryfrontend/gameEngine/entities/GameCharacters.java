package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;

public enum GameCharacters {
    PLAYER(R.drawable.test_player);
    private Bitmap spriteSheet; //Default image object

    private Bitmap[][] sprites = new Bitmap[7][4];

    //Gets rid of the scaling that the phone is natually trying to make us do
    private BitmapFactory.Options option = new BitmapFactory.Options();
    GameCharacters(int resourceId) {
        option.inScaled = false;
        /*
        The sprite sheet is decoded through BitmapFactory, where we need to get the context to get
        the resources in our res project folder, then we pass the resourceId to get the resourceId we want
         */
        spriteSheet = BitmapFactory.decodeResource(GameActivity.getGameContext().getResources(), resourceId, option);

        for(int j = 0; j < sprites.length; j++){
            for(int i = 0; i < sprites[j].length; i++){
                sprites[j][i] = getScaledMap(Bitmap.createBitmap(spriteSheet, 64 * i, 64 * j, 64, 64));
            }
        }
    }

    public Bitmap getSpriteSheet(){
        return spriteSheet;
    }

    public Bitmap getSprite(int yPos, int xPos){
        return sprites[yPos][xPos];
    }

    /*
    Scales the sprite up by 5 times;
     */
    public Bitmap getScaledMap(Bitmap bitmap){
        return Bitmap.createScaledBitmap(bitmap, bitmap.getWidth() * 5, bitmap.getHeight() * 5, false);
    }
}
