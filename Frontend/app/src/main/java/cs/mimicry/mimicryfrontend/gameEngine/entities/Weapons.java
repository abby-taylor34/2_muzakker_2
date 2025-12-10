package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.interfaces.BitmapMethods;

public enum Weapons implements BitmapMethods {

    BIG_SWORD(R.drawable.bigsword);
    Bitmap weaponImage;

    Weapons(int resourceId){
        option.inScaled = false;
        weaponImage = getScaledWeapon(BitmapFactory.decodeResource(GameActivity.getGameContext().getResources(), resourceId, option));
    }

    public Bitmap getWeaponImage(){
        return weaponImage;
    }

    public int getWidth(){
        return weaponImage.getWidth();
    }

    public int getHeight(){
        return weaponImage.getHeight();
    }
}
